package cn.localbundle.trade.domain.activity.service.discount.impl;

import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.service.discount.AbstractDiscountCalculateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 直减到指定价格。
 */
@Slf4j
@Service("N")
public class NCalculateService extends AbstractDiscountCalculateService {

    @Override
    public BigDecimal doCalculate(BigDecimal originalPrice, PackagePlanDiscountVO.PackageDiscount packageDiscount) {
        log.info("折扣计算-N discountType:{}", packageDiscount.getDiscountType().getCode());
        String marketExpr = packageDiscount.getMarketExpr();
        return new BigDecimal(marketExpr);
    }

}
