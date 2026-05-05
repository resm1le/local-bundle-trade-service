package cn.localbundle.trade.domain.activity.service.discount;

import cn.localbundle.trade.domain.activity.adapter.repository.IActivityRepository;
import cn.localbundle.trade.domain.activity.model.valobj.DiscountTypeEnum;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Slf4j
public abstract class AbstractDiscountCalculateService implements IDiscountCalculateService {

    @Resource
    protected IActivityRepository repository;

    @Override
    public BigDecimal calculate(String userId, BigDecimal originalPrice, PackagePlanDiscountVO.PackageDiscount packageDiscount) {
        // 先做标签人群过滤。
        if (DiscountTypeEnum.TAG.equals(packageDiscount.getDiscountType())) {
            boolean isCrowdRange = filterTagId(userId, packageDiscount.getTagId());
            if (!isCrowdRange) {
                log.info("折扣计算拦截，用户不在优惠标签范围内 userId:{}", userId);
                return originalPrice;
            }
        }
        // 再执行具体折扣计算。
        return doCalculate(originalPrice, packageDiscount);
    }

    // 标签过滤，仅允许命中标签的人群参与优惠。
    private boolean filterTagId(String userId, String tagId) {
        return repository.isTagCrowdRange(tagId, userId);
    }

    protected abstract BigDecimal doCalculate(BigDecimal originalPrice, PackagePlanDiscountVO.PackageDiscount packageDiscount);
}
