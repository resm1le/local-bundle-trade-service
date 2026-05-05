package cn.localbundle.trade.domain.trade.adapter.port;

import cn.localbundle.trade.domain.trade.model.entity.SkuStockDelayMessage;

import java.util.List;
import java.util.concurrent.TimeUnit;

public interface ISkuStockPort {

    boolean initAvailableStockIfAbsent(String stockKey, long availableStock);

    SkuStockPortResult reserve(String stockKey, String reservationKey, int quantity, long expireTimeMillis, long ttlMillis);

    SkuStockPortResult confirm(String reservationKey, long ttlMillis);

    SkuStockPortResult release(String stockKey, String reservationKey, int quantity, long ttlMillis);

    SkuStockPortResult refundRestock(String stockKey, String reservationKey, int quantity, long ttlMillis);

    Long getAvailableStock(String stockKey);

    void setAvailableStock(String stockKey, long availableStock);

    void offerDelayedRelease(SkuStockDelayMessage delayMessage, long delay, TimeUnit timeUnit);

    List<SkuStockDelayMessage> pollDelayedReleaseMessages(int maxCount);

    enum SkuStockPortResult {
        SUCCESS,
        ALREADY_PROCESSED,
        NOT_FOUND,
        OUT_OF_STOCK,
        INVALID_STATE
    }
}
