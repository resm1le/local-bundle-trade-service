package cn.localbundle.trade.domain.trade.service.stock;

import cn.localbundle.trade.domain.trade.adapter.port.ISkuStockPort;
import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockEntity;
import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;
import cn.localbundle.trade.domain.trade.model.valobj.SkuStockReservationStatusEnumVO;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkuStockServiceTest {

    @Mock
    private ITradeRepository repository;
    @Mock
    private ISkuStockPort skuStockPort;
    @InjectMocks
    private SkuStockService skuStockService;

    @Test
    void should_reserve_sku_stock_when_cache_is_ready() throws Exception {
        when(repository.querySkuStock("s01", "c01", "9890001"))
                .thenReturn(SkuStockEntity.builder()
                        .source("s01")
                        .channel("c01")
                        .goodsId("9890001")
                        .availableStock(5)
                        .reservedStock(0)
                        .soldStock(0)
                        .build());
        when(skuStockPort.reserve(eq(SkuStockSupport.buildAvailableKey("s01", "c01", "9890001")),
                eq(SkuStockSupport.buildReservationKey("sku_trade001")),
                eq(1),
                anyLong(),
                anyLong()))
                .thenReturn(ISkuStockPort.SkuStockPortResult.SUCCESS);

        String reservationId = skuStockService.reserveSkuStock(SkuStockReservationEntity.builder()
                .reservationId("sku_trade001")
                .outTradeNo("trade001")
                .userId("u1")
                .source("s01")
                .channel("c01")
                .goodsId("9890001")
                .quantity(1)
                .status(SkuStockReservationStatusEnumVO.RESERVED)
                .expireTime(new Date(System.currentTimeMillis() + 60_000))
                .build());

        Assertions.assertEquals("sku_trade001", reservationId);
        verify(skuStockPort).initAvailableStockIfAbsent(SkuStockSupport.buildAvailableKey("s01", "c01", "9890001"), 5L);
    }

    @Test
    void should_throw_when_sku_is_out_of_stock() {
        when(repository.querySkuStock("s01", "c01", "9890001"))
                .thenReturn(SkuStockEntity.builder()
                        .source("s01")
                        .channel("c01")
                        .goodsId("9890001")
                        .availableStock(0)
                        .build());
        when(skuStockPort.reserve(eq(SkuStockSupport.buildAvailableKey("s01", "c01", "9890001")),
                eq(SkuStockSupport.buildReservationKey("sku_trade002")),
                eq(1),
                anyLong(),
                anyLong()))
                .thenReturn(ISkuStockPort.SkuStockPortResult.OUT_OF_STOCK);

        AppException exception = Assertions.assertThrows(AppException.class, () -> skuStockService.reserveSkuStock(
                SkuStockReservationEntity.builder()
                        .reservationId("sku_trade002")
                        .outTradeNo("trade002")
                        .userId("u2")
                        .source("s01")
                        .channel("c01")
                        .goodsId("9890001")
                        .quantity(1)
                        .status(SkuStockReservationStatusEnumVO.RESERVED)
                        .expireTime(new Date(System.currentTimeMillis() + 60_000))
                        .build()
        ));

        Assertions.assertEquals(ResponseCode.E0107.getCode(), exception.getCode());
    }

    @Test
    void should_reconcile_redis_available_stock_with_db_snapshot() throws Exception {
        when(repository.queryAvailableSkuStockList()).thenReturn(Collections.singletonList(
                SkuStockEntity.builder()
                        .source("s01")
                        .channel("c01")
                        .goodsId("9890001")
                        .availableStock(3)
                        .reservedStock(1)
                        .soldStock(1)
                        .build()
        ));
        when(skuStockPort.getAvailableStock(SkuStockSupport.buildAvailableKey("s01", "c01", "9890001"))).thenReturn(1L);

        int diffCount = skuStockService.reconcileSkuStock();

        Assertions.assertEquals(1, diffCount);
        verify(skuStockPort).setAvailableStock(SkuStockSupport.buildAvailableKey("s01", "c01", "9890001"), 3L);
        verify(repository).reconcileSkuStock("s01", "c01", "9890001", 3, 1, 1, "reconcile_9890001");
    }
}
