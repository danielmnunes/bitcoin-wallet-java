package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "address",
        description = "Show the current Testnet receive address (tb1...)."
)
public final class AddressCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            System.out.println(service.address());
            return 0;
        } catch (Exception e) {
            System.err.println("address failed: " + e.getMessage());
            return 1;
        }
    }
}
