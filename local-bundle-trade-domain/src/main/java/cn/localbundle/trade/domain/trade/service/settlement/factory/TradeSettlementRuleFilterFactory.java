package cn.localbundle.trade.domain.trade.service.settlement.factory;

import cn.localbundle.trade.domain.trade.model.entity.TeamOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeSettlementRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.settlement.filter.EndRuleFilter;
import cn.localbundle.trade.domain.trade.service.settlement.filter.OutTradeNoRuleFilter;
import cn.localbundle.trade.domain.trade.service.settlement.filter.SCRuleFilter;
import cn.localbundle.trade.domain.trade.service.settlement.filter.SettableRuleFilter;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChainBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * @create 
 */
@Slf4j
@Service
public class TradeSettlementRuleFilterFactory {

    @Bean("tradeSettlementRuleFilter")
    public TradeRuleChain<TradeSettlementRuleCommandEntity,
            DynamicContext, TradeSettlementRuleFilterBackEntity> tradeSettlementRuleFilter(
            SCRuleFilter scRuleFilter,
            OutTradeNoRuleFilter outTradeNoRuleFilter,
            SettableRuleFilter settableRuleFilter,
            EndRuleFilter endRuleFilter) {
        return TradeRuleChainBuilder.build(
                scRuleFilter,
                outTradeNoRuleFilter,
                settableRuleFilter,
                endRuleFilter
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




