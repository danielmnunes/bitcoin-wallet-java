package wallet.bitcoin.wallet;

import org.bitcoinj.base.BitcoinNetwork;

import java.nio.file.Path;

/**
 * Immutable runtime configuration for the Testnet wallet.
 */
public record WalletConfig(Path dataDir, String filePrefix) {

    public static final String DEFAULT_FILE_PREFIX = "testnet";

    public WalletConfig {
        if (dataDir == null) {
            throw new IllegalArgumentException("dataDir is required");
        }
        if (filePrefix == null || filePrefix.isBlank()) {
            throw new IllegalArgumentException("filePrefix is required");
        }
    }

    public static WalletConfig defaults() {
        return new WalletConfig(Path.of("wallet-data"), DEFAULT_FILE_PREFIX);
    }

    public BitcoinNetwork network() {
        return BitcoinNetwork.TESTNET;
    }

    public Path walletFile() {
        return dataDir.resolve(filePrefix + ".wallet");
    }

    public Path chainFile() {
        return dataDir.resolve(filePrefix + ".spvchain");
    }
}
