package cn.localbundle.trade.domain.trade.service.refund.filter;

import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.domain.trade.service.refund.factory.TradeRefundRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 重复退款校验节点。
 */
@Slf4j
@Service
public class UniqueRefundNodeFilter extends AbstractTradeRuleHandler<TradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext, TradeRefundBehaviorEntity> {

    @Override
    public TradeRefundBehaviorEntity apply(TradeRefundCommandEntity tradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("退款过滤-重复退款校验 userId:{} outTradeNo:{}",
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());

        TradeOrderEntity tradeOrderEntity = dynamicContext.getTradeOrderEntity();
        TradeOrderStatusEnumVO tradeOrderStatusEnumVO = tradeOrderEntity.getTradeOrderStatusEnumVO();

        if (TradeOrderStatusEnumVO.CLOSE.equals(tradeOrderStatusEnumVO)) {
            log.info("退款过滤-订单已关闭，视为重复退款 userId:{} outTradeNo:{}",
                    tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());
            return TradeRefundBehaviorEntity.builder()
                    .userId(tradeRefundCommandEntity.getUserId())
                    .orderId(tradeOrderEntity.getOrderId())
                    .teamId(tradeOrderEntity.getTeamId())
                    .tradeRefundBehaviorEnum(TradeRefundBehaviorEntity.TradeRefundBehaviorEnum.REPEAT)
                    .build();
        }

        return next(tradeRefundCommandEntity, dynamicContext);
    }
}
