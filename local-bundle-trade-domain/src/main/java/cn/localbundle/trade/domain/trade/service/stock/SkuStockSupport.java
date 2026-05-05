package cn.localbundle.trade.domain.trade.service.stock;

public final class SkuStockSupport {

    private static final String AVAILABLE_KEY_PREFIX = "local_bundle_trade_sku_stock_available";
    private static final String RESERVATION_KEY_PREFIX = "local_bundle_trade_sku_stock_reservation";
    private static final String DELAY_QUEUE_KEY = "local_bundle_trade_sku_stock_release_delay_queue";

    private SkuStockSupport() {
    }

    public static String buildAvailableKey(String source, String channel, String goodsId) {
        return AVAILABLE_KEY_PREFIX + ":" + source + ":" + channel + ":" + goodsId;
    }

    public static String buildReservationKey(String reservationId) {
        return RESERVATION_KEY_PREFIX + ":" + reservationId;
    }

    public static String delayedQueueKey() {
        return DELAY_QUEUE_KEY;
    }
}
