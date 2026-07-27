package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "sync",
        description = "Connect to Testnet peers and synchronize the SPV chain."
)
public final class SyncCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            System.out.println("Syncing Testnet SPV chain (this may take a while)...");
            service.sync();
            System.out.println("Sync complete.");
            return 0;
        } catch (Exception e) {
            System.err.println("sync failed: " + e.getMessage());
            return 1;
        }
    }
}
