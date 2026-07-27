package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import wallet.bitcoin.wallet.BalanceView;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "balance",
        description = "Sync (if needed) and print available / estimated balances."
)
public final class BalanceCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            System.out.println("Refreshing wallet against Testnet...");
            BalanceView balance = service.balance();
            System.out.println("""
                    Available (spendable): %s BTC
                    Estimated (incl. pending): %s BTC
                    """.formatted(balance.availableBtc(), balance.estimatedBtc()));
            return 0;
        } catch (Exception e) {
            System.err.println("balance failed: " + e.getMessage());
            return 1;
        }
    }
}
