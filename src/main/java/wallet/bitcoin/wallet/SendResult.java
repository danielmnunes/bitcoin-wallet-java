package wallet.bitcoin.wallet;

/**
 * Outcome of broadcasting a payment.
 */
public record SendResult(String txId, String amountBtc, String destination) {
}
