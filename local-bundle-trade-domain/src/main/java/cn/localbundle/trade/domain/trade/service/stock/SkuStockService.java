package cn.localbundle.trade.domain.trade.service.stock;

import cn.localbundle.trade.domain.trade.adapter.port.ISkuStockPort;
import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockDelayMessage;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.SkuStockReservationStatusEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SkuStockService implements ISkuStockService {

    private static final long RESERVATION_TTL_MILLIS = TimeUnit.DAYS.toMillis(7);

    @Resource
    private ITradeRepository repository;
    @Resource
    private ISkuStockPort skuStockPort;

    @Override
    public String reserveSkuStock(SkuStockReservationEntity reservationEntity) throws Exception {
        if (StringUtils.isBlank(reservationEntity.getReservationId())) {
            reservationEntity.setReservationId("sku_" + reservationEntity.getOutTradeNo());
        }

        SkuStockEntity skuStockEntity = repository.querySkuStock(
                reservationEntity.getSource(), reservationEntity.getChannel(), reservationEntity.getGoodsId());
        if (null == skuStockEntity) {
            throw new AppException(ResponseCode.E0107);
        }

        String stockKey = SkuStockSupport.buildAvailableKey(
                reservationEntity.getSource(), reservationEntity.getChannel(), reservationEntity.getGoodsId());
        String reservationKey = SkuStockSupport.buildReservationKey(reservationEntity.getReservationId());
        skuStockPort.initAvailableStockIfAbsent(stockKey, skuStockEntity.getAvailableStock());

        ISkuStockPort.SkuStockPortResult result = skuStockPort.reserve(
                stockKey,
                reservationKey,
                reservationEntity.getQuantity(),
                reservationEntity.getExpireTime().getTime(),
                RESERVATION_TTL_MILLIS
        );

        if (ISkuStockPort.SkuStockPortResult.SUCCESS == result
                || ISkuStockPort.SkuStockPortResult.ALREADY_PROCESSED == result) {
            return reservationEntity.getReservationId();
        }

        if (ISkuStockPort.SkuStockPortResult.NOT_FOUND == result) {
            skuStockPort.setAvailableStock(stockKey, skuStockEntity.getAvailableStock());
            result = skuStockPort.reserve(
                    stockKey,
                    reservationKey,
                    reservationEntity.getQuantity(),
                    reservationEntity.getExpireTime().getTime(),
                    RESERVATION_TTL_MILLIS
            );
            if (ISkuStockPort.SkuStockPortResult.SUCCESS == result
                    || ISkuStockPort.SkuStockPortResult.ALREADY_PROCESSED == result) {
                return reservationEntity.getReservationId();
            }
        }

        if (ISkuStockPort.SkuStockPortResult.OUT_OF_STOCK == result) {
            throw new AppException(ResponseCode.E0107);
        }

        throw new AppException(ResponseCode.UN_ERROR.getCode(), "reserve sku stock failed");
    }

    @Override
    public void submitReleaseDelay(SkuStockDelayMessage delayMessage, long delayMinutes) {
        skuStockPort.offerDelayedRelease(delayMessage, delayMinutes, TimeUnit.MINUTES);
    }

    @Override
    public void confirmSkuStock(String reservationId, String bizNo) throws Exception {
        SkuStockReservationEntity reservationEntity = requireReservation(reservationId);
        if (SkuStockReservationStatusEnumVO.CONFIRMED == reservationEntity.getStatus()) {
            return;
        }
        if (SkuStockReservationStatusEnumVO.RELEASED == reservationEntity.getStatus()) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation already released");
        }

        String reservationKey = SkuStockSupport.buildReservationKey(reservationId);
        try {
            ISkuStockPort.SkuStockPortResult result = skuStockPort.confirm(reservationKey, RESERVATION_TTL_MILLIS);
            if (ISkuStockPort.SkuStockPortResult.INVALID_STATE == result) {
                throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation confirm invalid state");
            }
            repository.confirmSkuStock(reservationId, bizNo);
        } catch (Exception e) {
            repository.updateSkuStockReservationStatus(reservationId, SkuStockReservationStatusEnumVO.REPAIRING.getCode());
            throw e;
        }
    }

    @Override
    public void releaseSkuStock(String reservationId, String bizNo) throws Exception {
        SkuStockReservationEntity reservationEntity = requireReservation(reservationId);
        if (SkuStockReservationStatusEnumVO.RELEASED == reservationEntity.getStatus()) {
            return;
        }
        if (SkuStockReservationStatusEnumVO.CONFIRMED == reservationEntity.getStatus()) {
            return;
        }

        String stockKey = SkuStockSupport.buildAvailableKey(
                reservationEntity.getSource(), reservationEntity.getChannel(), reservationEntity.getGoodsId());
        String reservationKey = SkuStockSupport.buildReservationKey(reservationId);
        try {
            ISkuStockPort.SkuStockPortResult result = skuStockPort.release(
                    stockKey, reservationKey, reservationEntity.getQuantity(), RESERVATION_TTL_MILLIS);
            if (ISkuStockPort.SkuStockPortResult.INVALID_STATE == result) {
                throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation release invalid state");
            }
            repository.releaseReservedSkuStock(reservationId, bizNo);
        } catch (Exception e) {
            repository.updateSkuStockReservationStatus(reservationId, SkuStockReservationStatusEnumVO.REPAIRING.getCode());
            throw e;
        }
    }

    @Override
    public void refundRestockSkuStock(String reservationId, String bizNo) throws Exception {
        SkuStockReservationEntity reservationEntity = requireReservation(reservationId);
        if (SkuStockReservationStatusEnumVO.RELEASED == reservationEntity.getStatus()) {
            return;
        }
        if (SkuStockReservationStatusEnumVO.CONFIRMED != reservationEntity.getStatus()
                && SkuStockReservationStatusEnumVO.REPAIRING != reservationEntity.getStatus()) {
            return;
        }

        String stockKey = SkuStockSupport.buildAvailableKey(
                reservationEntity.getSource(), reservationEntity.getChannel(), reservationEntity.getGoodsId());
        String reservationKey = SkuStockSupport.buildReservationKey(reservationId);
        try {
            ISkuStockPort.SkuStockPortResult result = skuStockPort.refundRestock(
                    stockKey, reservationKey, reservationEntity.getQuantity(), RESERVATION_TTL_MILLIS);
            if (ISkuStockPort.SkuStockPortResult.INVALID_STATE == result) {
                throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation refund invalid state");
            }
            repository.refundRestockSkuStock(reservationId, bizNo);
        } catch (Exception e) {
            repository.updateSkuStockReservationStatus(reservationId, SkuStockReservationStatusEnumVO.REPAIRING.getCode());
            throw e;
        }
    }

    @Override
    public int processExpiredReleaseMessages(int maxCount) {
        List<SkuStockDelayMessage> messages = skuStockPort.pollDelayedReleaseMessages(maxCount);
        int processed = 0;
        for (SkuStockDelayMessage message : messages) {
            try {
                TradeOrderEntity tradeOrderEntity = repository.queryTradeOrderByReservationId(message.getReservationId());
                if (null != tradeOrderEntity) {
                    if (TradeOrderStatusEnumVO.COMPLETE == tradeOrderEntity.getTradeOrderStatusEnumVO()) {
                        continue;
                    }
                    if (TradeOrderStatusEnumVO.CLOSE == tradeOrderEntity.getTradeOrderStatusEnumVO()
                            && null != tradeOrderEntity.getOutTradeTime()) {
                        continue;
                    }
                }
                releaseSkuStock(message.getReservationId(), "delay_" + message.getOutTradeNo());
                processed++;
            } catch (Exception e) {
                log.error("process delayed sku stock release failed reservationId:{}", message.getReservationId(), e);
            }
        }
        return processed;
    }

    @Override
    public int reconcileSkuStock() throws Exception {
        int diffCount = 0;
        List<SkuStockEntity> skuStockEntities = repository.queryAvailableSkuStockList();
        for (SkuStockEntity skuStockEntity : skuStockEntities) {
            String stockKey = SkuStockSupport.buildAvailableKey(
                    skuStockEntity.getSource(), skuStockEntity.getChannel(), skuStockEntity.getGoodsId());
            Long redisAvailable = skuStockPort.getAvailableStock(stockKey);
            long dbAvailable = skuStockEntity.getAvailableStock();
            if (null == redisAvailable || redisAvailable.longValue() != dbAvailable) {
                skuStockPort.setAvailableStock(stockKey, dbAvailable);
                repository.reconcileSkuStock(
                        skuStockEntity.getSource(),
                        skuStockEntity.getChannel(),
                        skuStockEntity.getGoodsId(),
                        skuStockEntity.getAvailableStock(),
                        skuStockEntity.getReservedStock(),
                        skuStockEntity.getSoldStock(),
                        "reconcile_" + skuStockEntity.getGoodsId()
                );
                diffCount++;
            }
        }
        return diffCount;
    }

    @Override
    public int repairSkuStockReservations(int maxCount) throws Exception {
        int repaired = 0;
        List<SkuStockReservationEntity> reservations = repository.querySkuStockReservations(Arrays.asList(
                SkuStockReservationStatusEnumVO.REPAIRING.getCode(),
                SkuStockReservationStatusEnumVO.ERROR.getCode()
        ));
        for (SkuStockReservationEntity reservationEntity : reservations) {
            if (repaired >= maxCount) {
                break;
            }
            try {
                TradeOrderEntity tradeOrderEntity = repository.queryTradeOrderByReservationId(reservationEntity.getReservationId());
                if (null == tradeOrderEntity) {
                    releaseSkuStock(reservationEntity.getReservationId(), "repair_missing_order_" + reservationEntity.getReservationId());
                    repaired++;
                    continue;
                }

                if (TradeOrderStatusEnumVO.COMPLETE == tradeOrderEntity.getTradeOrderStatusEnumVO()) {
                    confirmSkuStock(reservationEntity.getReservationId(), "repair_confirm_" + tradeOrderEntity.getOutTradeNo());
                    repaired++;
                    continue;
                }

                if (TradeOrderStatusEnumVO.CLOSE == tradeOrderEntity.getTradeOrderStatusEnumVO()) {
                    if (null != tradeOrderEntity.getOutTradeTime()) {
                        refundRestockSkuStock(reservationEntity.getReservationId(), "repair_refund_" + tradeOrderEntity.getOutTradeNo());
                    } else {
                        releaseSkuStock(reservationEntity.getReservationId(), "repair_release_" + tradeOrderEntity.getOutTradeNo());
                    }
                    repaired++;
                    continue;
                }

                if (TradeOrderStatusEnumVO.CREATE == tradeOrderEntity.getTradeOrderStatusEnumVO()
                        && reservationEntity.getExpireTime().before(new Date())) {
                    releaseSkuStock(reservationEntity.getReservationId(), "repair_timeout_" + tradeOrderEntity.getOutTradeNo());
                    repaired++;
                }
            } catch (Exception e) {
                log.error("repair sku stock reservation failed reservationId:{}", reservationEntity.getReservationId(), e);
            }
        }
        return repaired;
    }

    @Override
    public Integer queryRepairingReservationCount() {
        return repository.queryRepairingSkuStockReservationCount();
    }

    private SkuStockReservationEntity requireReservation(String reservationId) {
        SkuStockReservationEntity reservationEntity = repository.querySkuStockReservation(reservationId);
        if (null == reservationEntity) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), "sku reservation does not exist");
        }
        return reservationEntity;
    }
}
