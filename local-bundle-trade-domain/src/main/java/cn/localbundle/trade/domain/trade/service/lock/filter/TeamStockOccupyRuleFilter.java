package cn.localbundle.trade.domain.trade.service.lock.filter;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.PackagePlanEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 组队库存占用校验。
 */
@Slf4j
@Service
public class TeamStockOccupyRuleFilter extends AbstractTradeRuleHandler<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeLockRuleFilterBackEntity apply(TradeLockRuleCommandEntity requestParameter, TradeLockRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("锁单规则过滤-组队库存占用校验 userId:{} activityId:{}",
                requestParameter.getUserId(), requestParameter.getActivityId());

        String teamId = requestParameter.getTeamId();
        if (StringUtils.isBlank(teamId)) {
            return TradeLockRuleFilterBackEntity.builder()
                    .userTakeOrderCount(dynamicContext.getUserTakeOrderCount())
                    .build();
        }

        PackagePlanEntity packagePlan = dynamicContext.getPackagePlan();
        Integer target = packagePlan.getTarget();
        Integer validTime = packagePlan.getValidTime();
        String teamStockKey = dynamicContext.generateTeamStockKey(teamId);
        String recoveryTeamStockKey = dynamicContext.generateRecoveryTeamStockKey(teamId);

        boolean status = repository.occupyTeamStock(teamStockKey, recoveryTeamStockKey, target, validTime);
        if (!status) {
            log.warn("锁单规则过滤-组队库存占用失败 userId:{} activityId:{} teamStockKey:{}",
                    requestParameter.getUserId(), requestParameter.getActivityId(), teamStockKey);
            throw new AppException(ResponseCode.E0008);
        }

        return TradeLockRuleFilterBackEntity.builder()
                .userTakeOrderCount(dynamicContext.getUserTakeOrderCount())
                .recoveryTeamStockKey(recoveryTeamStockKey)
                .build();
    }

}
