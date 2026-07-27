package wallet.bitcoin;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import wallet.bitcoin.cli.AddressCommand;
import wallet.bitcoin.cli.BalanceCommand;
import wallet.bitcoin.cli.CreateCommand;
import wallet.bitcoin.cli.InfoCommand;
import wallet.bitcoin.cli.RestoreCommand;
import wallet.bitcoin.cli.SendCommand;
import wallet.bitcoin.cli.SyncCommand;

@Command(
        name = "wallet-bitcoin",
        mixinStandardHelpOptions = true,
        version = "wallet-bitcoin 0.1.0",
        description = """
                Bitcoin Testnet HD wallet (BIP39 / P2WPKH) powered by bitcoinj.

                WARNING: Testnet only. Never use with real funds on mainnet.
                """,
        subcommands = {
                CreateCommand.class,
                RestoreCommand.class,
                AddressCommand.class,
                SyncCommand.class,
                BalanceCommand.class,
                SendCommand.class,
                InfoCommand.class,
                CommandLine.HelpCommand.class
        }
)
public final class WalletCli implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "warn");
        System.setProperty("org.slf4j.simpleLogger.showDateTime", "false");
        System.setProperty("org.slf4j.simpleLogger.log.org.bitcoinj.core.Context", "off");
        int exitCode = new CommandLine(new WalletCli()).execute(args);
        System.exit(exitCode);
    }
}
