package wallet.bitcoin.wallet;

import org.bitcoinj.base.Coin;

/**
 * Snapshot of spendable and estimated balances.
 */
public record BalanceView(Coin available, Coin estimated) {

    public String availableBtc() {
        return available.toPlainString();
    }

    public String estimatedBtc() {
        return estimated.toPlainString();
    }
}
