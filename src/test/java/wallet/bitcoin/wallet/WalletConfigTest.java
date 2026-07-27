package wallet.bitcoin.wallet;

import org.bitcoinj.base.Coin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletConfigTest {

    @Test
    void defaultsUseTestnetPrefixAndLocalDataDir() {
        WalletConfig config = WalletConfig.defaults();
        assertEquals(Path.of("wallet-data"), config.dataDir());
        assertEquals("testnet", config.filePrefix());
        assertEquals(org.bitcoinj.base.BitcoinNetwork.TESTNET, config.network());
        assertEquals("testnet", config.network().toString());
        assertEquals(Path.of("wallet-data", "testnet.wallet"), config.walletFile());
    }

    @Test
    void rejectsBlankFilePrefix(@TempDir Path tempDir) {
        assertThrows(IllegalArgumentException.class, () -> new WalletConfig(tempDir, " "));
    }
}

class CoinParsingTest {

    @Test
    void parseCoinAcceptsDecimalBtc() {
        Coin amount = Coin.parseCoin("0.001");
        assertTrue(amount.isPositive());
        assertEquals("0.001", amount.toPlainString());
    }

    @Test
    void parseCoinRejectsNonPositiveForSendSemantics() {
        Coin zero = Coin.parseCoin("0");
        assertFalse(zero.isPositive());
    }
}

class BalanceViewTest {

    @Test
    void exposesPlainBtcStrings() {
        BalanceView view = new BalanceView(Coin.parseCoin("1.5"), Coin.parseCoin("1.75"));
        assertEquals("1.5", view.availableBtc());
        assertEquals("1.75", view.estimatedBtc());
    }
}
