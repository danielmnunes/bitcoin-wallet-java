package wallet.bitcoin.wallet;

/**
 * Runtime status of the SPV wallet session.
 */
public record InfoView(
        String network,
        String status,
        int connectedPeers,
        int bestChainHeight,
        String receiveAddress,
        String availableBalanceBtc
) {
}
