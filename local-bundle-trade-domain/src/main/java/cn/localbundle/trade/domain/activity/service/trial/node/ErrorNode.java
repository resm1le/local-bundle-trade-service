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

/**
 * @create 2025-01-01 13:47
 */
@Slf4j
@Service
public class ErrorNode extends AbstractPackageQuoteSupport<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> {

    @Override
    protected PackageQuoteEntity doApply(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        log.info("package quote error node userId:{} requestParameter:{}",
                requestParameter.getUserId(), JSON.toJSONString(requestParameter));

        if (null == dynamicContext.getPackagePlanDiscountVO() || null == dynamicContext.getSkuVO()) {
            log.info("package quote dependency missing goodsId:{}", requestParameter.getGoodsId());
            throw new AppException(ResponseCode.E0002.getCode(), ResponseCode.E0002.getInfo());
        }

        return PackageQuoteEntity.builder().build();
    }

    @Override
    public ActivityStrategyHandler<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> get(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return defaultStrategyHandler;
    }

}





