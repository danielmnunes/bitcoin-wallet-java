package wallet.bitcoin.wallet;

import org.bitcoinj.base.Address;
import org.bitcoinj.base.Coin;
import org.bitcoinj.base.ScriptType;
import org.bitcoinj.core.Context;
import org.bitcoinj.core.Transaction;
import org.bitcoinj.kits.WalletAppKit;
import org.bitcoinj.utils.BriefLogFormatter;
import org.bitcoinj.wallet.DeterministicSeed;
import org.bitcoinj.wallet.KeyChainGroupStructure;
import org.bitcoinj.wallet.SendRequest;
import org.bitcoinj.wallet.Wallet;

import java.io.IOException;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Objects;

/**
 * High-level Testnet wallet operations backed by bitcoinj {@link WalletAppKit}.
 */
public final class BitcoinWalletService implements AutoCloseable {

    private final WalletConfig config;
    private WalletAppKit kit;

    public BitcoinWalletService(WalletConfig config) {
        this.config = Objects.requireNonNull(config, "config");
        BriefLogFormatter.init();
        Context.propagate(new Context());
    }

    public CreateResult create() throws Exception {
        ensureNoWallet();
        Files.createDirectories(config.dataDir());

        DeterministicSeed seed = DeterministicSeed.ofRandom(
                new SecureRandom(),
                DeterministicSeed.DEFAULT_SEED_ENTROPY_BITS,
                ""
        );
        seed.setCreationTime(Instant.now());

        startKit(KitMode.OFFLINE, seed);
        try {
            String mnemonic = Objects.requireNonNull(
                    kit.wallet().getKeyChainSeed().getMnemonicString(),
                    "mnemonic"
            );
            String address = kit.wallet().currentReceiveAddress().toString();
            return new CreateResult(mnemonic, address);
        } finally {
            stopKit();
        }
    }

    public CreateResult restore(String mnemonic) throws Exception {
        Objects.requireNonNull(mnemonic, "mnemonic");
        String normalized = mnemonic.trim().replaceAll("\\s+", " ");
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Mnemonic must not be blank");
        }

        Files.createDirectories(config.dataDir());
        DeterministicSeed seed = DeterministicSeed.ofMnemonic(normalized, "", Instant.EPOCH);

        startKit(KitMode.OFFLINE, seed);
        try {
            String address = kit.wallet().currentReceiveAddress().toString();
            return new CreateResult(normalized, address);
        } finally {
            stopKit();
        }
    }

    public String address() throws Exception {
        ensureWalletExists();
        startKit(KitMode.OFFLINE, null);
        try {
            return kit.wallet().currentReceiveAddress().toString();
        } finally {
            stopKit();
        }
    }

    public void sync() throws Exception {
        ensureWalletExists();
        startKit(KitMode.SYNC, null);
        stopKit();
    }

    public BalanceView balance() throws Exception {
        ensureWalletExists();
        startKit(KitMode.SYNC, null);
        try {
            Wallet wallet = kit.wallet();
            return new BalanceView(
                    wallet.getBalance(Wallet.BalanceType.AVAILABLE),
                    wallet.getBalance(Wallet.BalanceType.ESTIMATED)
            );
        } finally {
            stopKit();
        }
    }

    public SendResult send(String destination, String amountBtc) throws Exception {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(amountBtc, "amountBtc");
        ensureWalletExists();

        Coin amount = Coin.parseCoin(amountBtc.trim());
        if (!amount.isPositive()) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        startKit(KitMode.SYNC, null);
        try {
            Wallet wallet = kit.wallet();
            Address to = wallet.parseAddress(destination.trim());
            SendRequest request = SendRequest.to(to, amount);
            Wallet.SendResult result = wallet.sendCoins(kit.peerGroup(), request);
            Transaction tx = result.transaction();
            try {
                result.awaitRelayed().get();
            } catch (Exception ignored) {
                // Transaction is already committed; peer acknowledgement is best-effort for CLI UX.
            }
            return new SendResult(tx.getTxId().toString(), amount.toPlainString(), to.toString());
        } finally {
            stopKit();
        }
    }

    public InfoView info() throws Exception {
        ensureWalletExists();
        startKit(KitMode.OFFLINE, null);
        try {
            Wallet wallet = kit.wallet();
            int peers = kit.peerGroup().numConnectedPeers();
            int height = kit.chain().getBestChainHeight();
            return new InfoView(
                    config.network().toString(),
                    kit.state().toString(),
                    peers,
                    height,
                    wallet.currentReceiveAddress().toString(),
                    wallet.getBalance(Wallet.BalanceType.AVAILABLE).toPlainString()
            );
        } finally {
            stopKit();
        }
    }

    public boolean walletExists() {
        return Files.exists(config.walletFile());
    }

    private enum KitMode {
        /** Create/load wallet files without contacting peers. */
        OFFLINE,
        /** Connect and wait until the SPV chain is synchronized. */
        SYNC
    }

    private void startKit(KitMode mode, DeterministicSeed restoreSeed) {
        if (kit != null) {
            throw new IllegalStateException("Wallet kit is already running");
        }

        Context.propagate(new Context());

        WalletAppKit appKit = new WalletAppKit(
                config.network(),
                ScriptType.P2WPKH,
                KeyChainGroupStructure.BIP32,
                config.dataDir().toFile(),
                config.filePrefix()
        );
        appKit.setBlockingStartup(mode == KitMode.SYNC);
        appKit.setAutoSave(true);
        if (mode == KitMode.OFFLINE) {
            // Empty peer list skips DNS discovery; useful for create/address/info.
            appKit.setPeerNodes();
        }
        if (restoreSeed != null) {
            appKit.restoreWalletFromSeed(restoreSeed);
        }

        appKit.startAsync();
        appKit.awaitRunning();
        this.kit = appKit;
    }

    private void stopKit() {
        if (kit == null) {
            return;
        }
        try {
            kit.close();
        } finally {
            kit = null;
        }
    }

    private void ensureWalletExists() throws IOException {
        if (!walletExists()) {
            throw new IOException(
                    "No wallet found at %s. Run 'create' or 'restore' first.".formatted(config.walletFile())
            );
        }
    }

    private void ensureNoWallet() throws IOException {
        if (walletExists()) {
            throw new IOException(
                    "Wallet already exists at %s. Delete wallet-data/ or use 'restore'.".formatted(config.walletFile())
            );
        }
    }

    @Override
    public void close() {
        stopKit();
    }
}
