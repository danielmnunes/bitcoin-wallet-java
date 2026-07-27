package wallet.bitcoin.cli;

import picocli.CommandLine.Command;
import wallet.bitcoin.wallet.BitcoinWalletService;
import wallet.bitcoin.wallet.InfoView;
import wallet.bitcoin.wallet.WalletConfig;

import java.util.concurrent.Callable;

@Command(
        name = "info",
        description = "Show network, chain height, address and local balance."
)
public final class InfoCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        try (BitcoinWalletService service = new BitcoinWalletService(WalletConfig.defaults())) {
            InfoView info = service.info();
            System.out.println("""
                    Network:          %s
                    Kit status:       %s
                    Connected peers:  %d
                    Best chain height:%d
                    Receive address:  %s
                    Available balance:%s BTC
                    """.formatted(
                    info.network(),
                    info.status(),
                    info.connectedPeers(),
                    info.bestChainHeight(),
                    info.receiveAddress(),
                    info.availableBalanceBtc()
            ));
            return 0;
        } catch (Exception e) {
            System.err.println("info failed: " + e.getMessage());
            return 1;
        }
    }
}
