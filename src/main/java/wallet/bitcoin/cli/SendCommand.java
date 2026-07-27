package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.SendResult;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "send",
        description = "Send Testnet BTC to an address after syncing."
)
public final class SendCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Destination Testnet address (tb1...).")
    private String address;

    @Parameters(index = "1", description = "Amount in BTC, e.g. 0.001")
    private String amountBtc;

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            System.out.println("Syncing and sending...");
            SendResult result = service.send(address, amountBtc);
            System.out.println("""
                    Sent %s BTC to %s
                    TxID: %s
                    """.formatted(result.amountBtc(), result.destination(), result.txId()));
            return 0;
        } catch (Exception e) {
            System.err.println("send failed: " + e.getMessage());
            return 1;
        }
    }
}
