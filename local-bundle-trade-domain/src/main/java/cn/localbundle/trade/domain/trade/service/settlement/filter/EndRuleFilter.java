package cn.localbundle.trade.domain.trade.service.settlement.filter;

import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.domain.trade.service.settlement.factory.TradeSettlementRuleFilterFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 结算链结束节点。
 */
@Slf4j
@Service
public class EndRuleFilter extends AbstractTradeRuleHandler<TradeSettlementRuleCommandEntity, TradeSettlementRuleFilterFactory.DynamicContext, TradeSettlementRuleFilterBackEntity> {

    @Override
    public TradeSettlementRuleFilterBackEntity apply(TradeSettlementRuleCommandEntity requestParameter, TradeSettlementRuleFilterFactory.DynamicContext dynamicContext) {
        log.info("结算规则过滤-结束节点 userId:{} outTradeNo:{}",
                requestParameter.getUserId(), requestParameter.getOutTradeNo());

        TeamOrderEntity teamOrderEntity = dynamicContext.getTeamOrderEntity();
        return TradeSettlementRuleFilterBackEntity.builder()
                .teamId(teamOrderEntity.getTeamId())
                .activityId(teamOrderEntity.getActivityId())
                .targetCount(teamOrderEntity.getTargetCount())
                .completeCount(teamOrderEntity.getCompleteCount())
                .lockCount(teamOrderEntity.getLockCount())
                .status(teamOrderEntity.getStatus())
                .validStartTime(teamOrderEntity.getValidStartTime())
                .validEndTime(teamOrderEntity.getValidEndTime())
                .notifyConfigVO(teamOrderEntity.getNotifyConfigVO())
                .skuReservationId(dynamicContext.getTradeOrderEntity().getSkuReservationId())
                .build();
    }

}
