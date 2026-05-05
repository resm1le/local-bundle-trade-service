package cn.localbundle.trade.domain.trade.service.refund.factory;

import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.service.refund.filter.DataNodeFilter;
import cn.localbundle.trade.domain.trade.service.refund.filter.RefundOrderNodeFilter;
import cn.localbundle.trade.domain.trade.service.refund.filter.UniqueRefundNodeFilter;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChainBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * 退款规则过滤链工厂。
 */
@Service
public class TradeRefundRuleFilterFactory {

    @Bean("tradeRefundRuleFilter")
    public TradeRuleChain<TradeRefundCommandEntity, TradeRefundRuleFilterFactory.DynamicContext, TradeRefundBehaviorEntity> tradeRefundRuleFilter(
            DataNodeFilter dataNodeFilter,
            UniqueRefundNodeFilter uniqueRefundNodeFilter,
            RefundOrderNodeFilter refundOrderNodeFilter) {
        return TradeRuleChainBuilder.build(
                dataNodeFilter,
                uniqueRefundNodeFilter,
                refundOrderNodeFilter
        );
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DynamicContext {

        private TradeOrderEntity tradeOrderEntity;

        private TeamOrderEntity teamOrderEntity;
    }
}
