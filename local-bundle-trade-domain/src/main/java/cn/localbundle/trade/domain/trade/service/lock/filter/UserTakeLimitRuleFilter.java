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
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 用户参与次数校验。
 */
@Slf4j
@Service
public class UserTakeLimitRuleFilter extends AbstractTradeRuleHandler<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeLockRuleFilterBackEntity apply(TradeLockRuleCommandEntity requestParameter, TradeLockRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("锁单规则过滤-用户参与次数校验 userId:{} activityId:{}",
                requestParameter.getUserId(), requestParameter.getActivityId());

        PackagePlanEntity packagePlan = dynamicContext.getPackagePlan();
        Integer count = repository.queryOrderCountByActivityId(
                requestParameter.getActivityId(), requestParameter.getUserId());

        if (packagePlan.getTakeLimitCount() != null && count >= packagePlan.getTakeLimitCount()) {
            log.info("锁单规则过滤-用户参与次数超限 activityId:{}", requestParameter.getActivityId());
            throw new AppException(ResponseCode.E0103);
        }

        dynamicContext.setUserTakeOrderCount(count);
        return next(requestParameter, dynamicContext);
    }

}
