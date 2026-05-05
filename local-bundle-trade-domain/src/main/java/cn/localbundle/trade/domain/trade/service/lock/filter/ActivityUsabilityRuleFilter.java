package cn.localbundle.trade.domain.trade.service.lock.filter;

import cn.localbundle.trade.domain.trade.adapter.repository.ITradeRepository;
import cn.localbundle.trade.domain.trade.model.entity.PackagePlanEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeLockRuleFilterBackEntity;
import cn.localbundle.trade.domain.trade.service.lock.factory.TradeLockRuleFilterFactory;
import cn.localbundle.trade.domain.trade.service.rule.AbstractTradeRuleHandler;
import cn.localbundle.trade.types.enums.ActivityStatusEnumVO;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 套餐方案可用性校验。
 */
@Slf4j
@Service
public class ActivityUsabilityRuleFilter extends AbstractTradeRuleHandler<TradeLockRuleCommandEntity, TradeLockRuleFilterFactory.DynamicContext, TradeLockRuleFilterBackEntity> {

    @Resource
    private ITradeRepository repository;

    @Override
    public TradeLockRuleFilterBackEntity apply(TradeLockRuleCommandEntity requestParameter, TradeLockRuleFilterFactory.DynamicContext dynamicContext) throws Exception {
        log.info("锁单规则过滤-套餐方案可用性校验 userId:{} activityId:{}",
                requestParameter.getUserId(), requestParameter.getActivityId());

        PackagePlanEntity packagePlan = repository.queryPackagePlanById(requestParameter.getActivityId());
        if (!ActivityStatusEnumVO.EFFECTIVE.equals(packagePlan.getStatus())) {
            log.info("套餐方案不可用 activityId:{}", requestParameter.getActivityId());
            throw new AppException(ResponseCode.E0101);
        }

        Date currentTime = new Date();
        if (currentTime.before(packagePlan.getStartTime()) || currentTime.after(packagePlan.getEndTime())) {
            log.info("套餐方案不在有效期内 activityId:{}", requestParameter.getActivityId());
            throw new AppException(ResponseCode.E0102);
        }

        dynamicContext.setPackagePlan(packagePlan);
        return next(requestParameter, dynamicContext);
    }

}
