package cn.localbundle.trade.domain.activity.service.trial.node;

import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.service.trial.AbstractPackageQuoteSupport;
import cn.localbundle.trade.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import cn.localbundle.trade.domain.activity.service.trial.router.ActivityStrategyHandler;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 */
@Slf4j
@Service
public class SwitchNode extends AbstractPackageQuoteSupport<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> {

    @Resource
    private PackageQuoteNode packageQuoteNode;

    @Override
    public PackageQuoteEntity doApply(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        log.info("package quote switch node start userId:{} requestParameter:{}",
                requestParameter.getUserId(), JSON.toJSONString(requestParameter));

        String userId = requestParameter.getUserId();

        if (repository.downgradeSwitch()) {
            log.info("package quote switch downgraded userId:{}", userId);
            throw new AppException(ResponseCode.E0003.getCode(), ResponseCode.E0003.getInfo());
        }

        if (!repository.cutRange(userId)) {
            log.info("package quote switch user out of range userId:{}", userId);
            throw new AppException(ResponseCode.E0004.getCode(), ResponseCode.E0004.getInfo());
        }

        return router(requestParameter, dynamicContext);
    }

    @Override
    public ActivityStrategyHandler<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> get(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return packageQuoteNode;
    }

}




