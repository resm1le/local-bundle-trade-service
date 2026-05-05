package cn.localbundle.trade.domain.activity.service.trial.node;

import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.SkuVO;
import cn.localbundle.trade.domain.activity.service.discount.IDiscountCalculateService;
import cn.localbundle.trade.domain.activity.service.trial.AbstractPackageQuoteSupport;
import cn.localbundle.trade.domain.activity.service.trial.factory.DefaultActivityStrategyFactory;
import cn.localbundle.trade.domain.activity.service.trial.router.ActivityStrategyHandler;
import cn.localbundle.trade.domain.activity.service.trial.thread.QueryPackagePlanDiscountVOThreadTask;
import cn.localbundle.trade.domain.activity.service.trial.thread.QuerySkuVOFromDBThreadTask;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 套餐报价核心节点，负责并发加载套餐与 SKU 信息并计算支付价格。
 */
@Slf4j
@Service
public class PackageQuoteNode extends AbstractPackageQuoteSupport<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> {

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    @Resource
    private Map<String, IDiscountCalculateService> discountCalculateServiceMap;

    @Resource
    private ErrorNode errorNode;

    @Resource
    private TagNode tagNode;

    @Override
    protected void multiThread(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext)
            throws ExecutionException, InterruptedException, TimeoutException {
        QueryPackagePlanDiscountVOThreadTask queryPackagePlanDiscountVOThreadTask =
                new QueryPackagePlanDiscountVOThreadTask(
                        requestParameter.getActivityId(),
                        requestParameter.getSource(),
                        requestParameter.getChannel(),
                        requestParameter.getGoodsId(),
                        repository);
        FutureTask<PackagePlanDiscountVO> packagePlanDiscountFuture = new FutureTask<>(queryPackagePlanDiscountVOThreadTask);
        threadPoolExecutor.execute(packagePlanDiscountFuture);

        QuerySkuVOFromDBThreadTask querySkuVOFromDBThreadTask =
                new QuerySkuVOFromDBThreadTask(requestParameter.getGoodsId(), repository);
        FutureTask<SkuVO> skuFuture = new FutureTask<>(querySkuVOFromDBThreadTask);
        threadPoolExecutor.execute(skuFuture);

        dynamicContext.setPackagePlanDiscountVO(packagePlanDiscountFuture.get(timeout, TimeUnit.MILLISECONDS));
        dynamicContext.setSkuVO(skuFuture.get(timeout, TimeUnit.MILLISECONDS));

        log.info("package quote data loaded userId:{}", requestParameter.getUserId());
    }

    @Override
    public PackageQuoteEntity doApply(PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        log.info("package quote node userId:{} requestParameter:{}",
                requestParameter.getUserId(), JSON.toJSONString(requestParameter));

        PackagePlanDiscountVO packagePlanDiscountVO = dynamicContext.getPackagePlanDiscountVO();
        if (packagePlanDiscountVO == null) {
            return router(requestParameter, dynamicContext);
        }

        PackagePlanDiscountVO.PackageDiscount packageDiscount = packagePlanDiscountVO.getPackageDiscount();
        SkuVO skuVO = dynamicContext.getSkuVO();
        if (packageDiscount == null || skuVO == null) {
            return router(requestParameter, dynamicContext);
        }

        IDiscountCalculateService discountCalculateService = discountCalculateServiceMap.get(packageDiscount.getMarketPlan());
        if (discountCalculateService == null) {
            log.info("discount calculator not found marketPlan:{} services:{}",
                    packageDiscount.getMarketPlan(), JSON.toJSONString(discountCalculateServiceMap.keySet()));
            throw new AppException(ResponseCode.E0001.getCode(), ResponseCode.E0001.getInfo());
        }

        BigDecimal payPrice = discountCalculateService.calculate(
                requestParameter.getUserId(), skuVO.getOriginalPrice(), packageDiscount);
        dynamicContext.setDeductionPrice(skuVO.getOriginalPrice().subtract(payPrice));
        dynamicContext.setPayPrice(payPrice);

        return router(requestParameter, dynamicContext);
    }

    @Override
    public ActivityStrategyHandler<PackageQuoteRequestEntity, DefaultActivityStrategyFactory.DynamicContext, PackageQuoteEntity> get(
            PackageQuoteRequestEntity requestParameter, DefaultActivityStrategyFactory.DynamicContext dynamicContext) throws Exception {
        if (dynamicContext.getPackagePlanDiscountVO() == null
                || dynamicContext.getSkuVO() == null
                || dynamicContext.getDeductionPrice() == null) {
            return errorNode;
        }

        return tagNode;
    }

}

