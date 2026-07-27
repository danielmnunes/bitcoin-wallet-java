package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.CreateResult;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "create",
        description = "Create a new Testnet HD wallet and print the BIP39 mnemonic once."
)
public final class CreateCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            CreateResult result = service.create();
            System.out.println("""
                    Wallet created on Bitcoin Testnet.

                    IMPORTANT: Write down this mnemonic and store it offline.
                    Anyone with these words can spend your test coins.
                    The phrase will not be shown again by this CLI.

                    Mnemonic:
                    %s

                    Receive address:
                    %s
                    """.formatted(result.mnemonic(), result.receiveAddress()));
            return 0;
        } catch (Exception e) {
            System.err.println("create failed: " + e.getMessage());
            return 1;
        }
    }
}
