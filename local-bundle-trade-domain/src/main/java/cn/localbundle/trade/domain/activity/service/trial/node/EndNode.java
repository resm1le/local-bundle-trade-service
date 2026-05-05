package cn.localbundle.trade.domain.activity.service.trial.node;

import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.SkuVO;
import cn.localbundle.trade.domain.activity.service.trial.AbstractPackageQuoteSupport;
import cn.localbundle.trade.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import cn.localbundle.trade.domain.activity.service.trial.router.ActivityStrategyHandler;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 套餐报价结果收口节点。
 */
@Slf4j
@Service
public class EndNode extends AbstractPackageQuoteSupport<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> {

    @Override
    public PackageQuoteEntity doApply(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        log.info("package quote end node userId:{} requestParameter:{}",
                requestParameter.getUserId(), JSON.toJSONString(requestParameter));

        PackagePlanDiscountVO packagePlanDiscountVO = dynamicContext.getPackagePlanDiscountVO();
        SkuVO skuVO = dynamicContext.getSkuVO();
        BigDecimal deductionPrice = dynamicContext.getDeductionPrice();
        BigDecimal payPrice = dynamicContext.getPayPrice();

        return PackageQuoteEntity.builder()
                .goodsId(skuVO.getGoodsId())
                .goodsName(skuVO.getGoodsName())
                .originalPrice(skuVO.getOriginalPrice())
                .deductionPrice(deductionPrice)
                .payPrice(payPrice)
                .targetCount(packagePlanDiscountVO.getTarget())
                .startTime(packagePlanDiscountVO.getStartTime())
                .endTime(packagePlanDiscountVO.getEndTime())
                .isVisible(dynamicContext.isVisible())
                .isEnable(dynamicContext.isEnable())
                .packagePlanDiscountVO(packagePlanDiscountVO)
                .build();
    }

    @Override
    public ActivityStrategyHandler<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> get(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        return defaultStrategyHandler;
    }

}

