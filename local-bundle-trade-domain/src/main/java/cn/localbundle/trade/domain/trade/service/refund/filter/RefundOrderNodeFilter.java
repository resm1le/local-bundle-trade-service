package cn.localbundle.trade.domain.trade.service.refund.filter;

import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundOrderEntity;
import cn.localbundle.trade.domain.trade.model.valobj.RefundTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.domain.trade.service.refund.business.IRefundOrderStrategy;
import cn.localbundle.trade.domain.trade.service.refund.factory.TradeRefundRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 退款策略执行节点。
 */
@Slf4j
@Service
public class RefundOrderNodeFilter extends AbstractTradeRuleHandler<TradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext, TradeRefundBehaviorEntity> {

    @Resource
    private Map<String, IRefundOrderStrategy> refundOrderStrategyMap;

    @Override
    public TradeRefundBehaviorEntity apply(TradeRefundCommandEntity tradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("退款过滤-执行退款策略 userId:{} outTradeNo:{}",
                tradeRefundCommandEntity.getUserId(), tradeRefundCommandEntity.getOutTradeNo());

        TradeOrderEntity tradeOrderEntity = dynamicContext.getTradeOrderEntity();
        TradeOrderStatusEnumVO tradeOrderStatusEnumVO = tradeOrderEntity.getTradeOrderStatusEnumVO();

        TeamOrderEntity teamOrderEntity = dynamicContext.getTeamOrderEntity();
        cn.localbundle.trade.types.enums.TeamOrderStatusEnumVO teamOrderStatusEnumVO = teamOrderEntity.getStatus();

        RefundTypeEnumVO refundType = RefundTypeEnumVO.getRefundStrategy(teamOrderStatusEnumVO, tradeOrderStatusEnumVO);
        IRefundOrderStrategy refundOrderStrategy = refundOrderStrategyMap.get(refundType.getStrategy());

        refundOrderStrategy.refundOrder(TradeRefundOrderEntity.builder()
                .userId(tradeRefundCommandEntity.getUserId())
                .orderId(tradeOrderEntity.getOrderId())
                .teamId(tradeOrderEntity.getTeamId())
                .activityId(teamOrderEntity.getActivityId())
                .outTradeNo(tradeRefundCommandEntity.getOutTradeNo())
                .skuReservationId(tradeOrderEntity.getSkuReservationId())
                .source(tradeOrderEntity.getSource())
                .channel(tradeOrderEntity.getChannel())
                .goodsId(tradeOrderEntity.getGoodsId())
                .build());

        return TradeRefundBehaviorEntity.builder()
                .userId(tradeRefundCommandEntity.getUserId())
                .orderId(tradeOrderEntity.getOrderId())
                .teamId(tradeOrderEntity.getTeamId())
                .tradeRefundBehaviorEnum(TradeRefundBehaviorEntity.TradeRefundBehaviorEnum.SUCCESS)
                .build();
    }
}
