package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.CreateResult;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "restore",
        description = "Restore a Testnet wallet from a BIP39 mnemonic."
)
public final class RestoreCommand implements Callable<Integer> {

    @Option(
            names = {"-m", "--mnemonic"},
            required = true,
            description = "BIP39 mnemonic words (12/15/18/21/24), quoted as a single string."
    )
    private String mnemonic;

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            CreateResult result = service.restore(mnemonic);
            System.out.println("""
                    Wallet restored on Bitcoin Testnet.

                    Receive address:
                    %s

                    Run 'sync' next to download the chain and discover funds.
                    """.formatted(result.receiveAddress()));
            return 0;
        } catch (Exception e) {
            System.err.println("restore failed: " + e.getMessage());
            return 1;
        }
    }
}
