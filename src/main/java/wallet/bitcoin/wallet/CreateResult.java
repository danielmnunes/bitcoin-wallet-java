package wallet.bitcoin.wallet;

/**
 * Outcome of creating a new HD wallet.
 */
public record CreateResult(String mnemonic, String receiveAddress) {
}
