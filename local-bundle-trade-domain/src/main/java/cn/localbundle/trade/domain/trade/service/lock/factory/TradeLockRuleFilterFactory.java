package cn.localbundle.trade.domain.trade.service.lock.factory;

import cn.localbundle.trade.domain.trade.model.entity.PackagePlanEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.lock.filter.ActivityUsabilityRuleFilter;
import cn.localbundle.trade.domain.trade.service.lock.filter.SkuStockReserveRuleFilter;
import cn.localbundle.trade.domain.trade.service.lock.filter.TeamStockOccupyRuleFilter;
import cn.localbundle.trade.domain.trade.service.lock.filter.UserTakeLimitRuleFilter;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChain;
import cn.localbundle.trade.domain.trade.service.rule.TradeRuleChainBuilder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * @create 
 */
@Slf4j
@Service
public class TradeLockRuleFilterFactory {

    private static final String teamStockKey = "local_bundle_trade_team_stock_key_";

    @Bean("tradeRuleFilter")
    public TradeRuleChain<TradeLockRuleCommandEntity, DynamicContext, TradeLockRuleFilterBackEntity> tradeRuleFilter(
            ActivityUsabilityRuleFilter activityUsabilityRuleFilter,
            UserTakeLimitRuleFilter userTakeLimitRuleFilter,
            TeamStockOccupyRuleFilter teamStockOccupyRuleFilter,
            SkuStockReserveRuleFilter skuStockReserveRuleFilter) {
        return TradeRuleChainBuilder.build(
                activityUsabilityRuleFilter,
                userTakeLimitRuleFilter,
                teamStockOccupyRuleFilter,
                skuStockReserveRuleFilter
        );
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DynamicContext {

        private PackagePlanEntity packagePlan;

        private Integer userTakeOrderCount;

        public String generateTeamStockKey(String teamId) {
            if (StringUtils.isBlank(teamId)) return null;
            return TradeLockRuleFilterFactory.generateTeamStockKey(packagePlan.getActivityId(), teamId);
        }

        public String generateRecoveryTeamStockKey(String teamId) {
            if (StringUtils.isBlank(teamId)) return null;
            return TradeLockRuleFilterFactory.generateRecoveryTeamStockKey(packagePlan.getActivityId(), teamId);
        }

    }

    public static String generateTeamStockKey(Long activityId, String teamId){
        return teamStockKey + activityId + "_" + teamId;
    }

    public static String generateRecoveryTeamStockKey(Long activityId, String teamId) {
        return teamStockKey + activityId + "_" + teamId + "_recovery";
    }

}

