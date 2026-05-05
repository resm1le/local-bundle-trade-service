package cn.localbundle.trade.domain.trade.service.lock.filter;

import cn.localbundle.trade.domain.trade.model.entity.SkuStockReservationEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.model.valobj.SkuStockReservationStatusEnumVO;
import cn.localbundle.trade.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import cn.localbundle.trade.domain.trade.service.stock.SkuStockSupport;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;

@Service
public class SkuStockReserveRuleFilter extends AbstractTradeRuleHandler<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> {

    @Resource
    private ISkuStockService skuStockService;

    @Override
    public TradeLockRuleFilterBackEntity apply(TradeLockRuleCommandEntity requestParameter, TradeLockRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        Date expireTime = calculateExpireTime(dynamicContext.getPackagePlan().getValidTime());
        String reservationId = skuStockService.reserveSkuStock(SkuStockReservationEntity.builder()
                .reservationId("sku_" + requestParameter.getOutTradeNo())
                .outTradeNo(requestParameter.getOutTradeNo())
                .userId(requestParameter.getUserId())
                .source(requestParameter.getSource())
                .channel(requestParameter.getChannel())
                .goodsId(requestParameter.getGoodsId())
                .quantity(1)
                .status(SkuStockReservationStatusEnumVO.RESERVED)
                .expireTime(expireTime)
                .lockRequestId(requestParameter.getOutTradeNo())
                .build());

        return TradeLockRuleFilterBackEntity.builder()
                .userTakeOrderCount(dynamicContext.getUserTakeOrderCount())
                .recoveryTeamStockKey(dynamicContext.generateRecoveryTeamStockKey(requestParameter.getTeamId()))
                .skuReservationId(reservationId)
                .skuStockKey(SkuStockSupport.buildAvailableKey(
                        requestParameter.getSource(), requestParameter.getChannel(), requestParameter.getGoodsId()))
                .build();
    }

    private Date calculateExpireTime(Integer validTimeMinutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.MINUTE, validTimeMinutes);
        return calendar.getTime();
    }
}
