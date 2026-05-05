package cn.localbundle.trade.domain.trade.service.stock;

import cn.localbundle.trade.domain.trade.model.entity.SkuStockDelayMessage;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;

public interface ISkuStockService {

    String reserveSkuStock(SkuStockReservationEntity reservationEntity) throws Exception;

    void submitReleaseDelay(SkuStockDelayMessage delayMessage, long delayMinutes);

    void confirmSkuStock(String reservationId, String bizNo) throws Exception;

    void releaseSkuStock(String reservationId, String bizNo) throws Exception;

    void refundRestockSkuStock(String reservationId, String bizNo) throws Exception;

    int processExpiredReleaseMessages(int maxCount);

    int reconcileSkuStock() throws Exception;

    int repairSkuStockReservations(int maxCount) throws Exception;

    Integer queryRepairingReservationCount();
}
