package cn.localbundle.trade.domain.activity.service.discount.impl;

import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.service.discount.AbstractDiscountCalculateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 折扣计算。
 */
@Slf4j
@Service("ZK")
public class ZKCalculateService extends AbstractDiscountCalculateService {

    @Override
    public BigDecimal doCalculate(BigDecimal originalPrice, PackagePlanDiscountVO.PackageDiscount packageDiscount) {
        log.info("折扣计算-ZK discountType:{}", packageDiscount.getDiscountType().getCode());

        String marketExpr = packageDiscount.getMarketExpr();
        BigDecimal deductionPrice = originalPrice.multiply(new BigDecimal(marketExpr)).setScale(0, RoundingMode.DOWN);
        if (deductionPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return new BigDecimal("0.01");
        }

        return deductionPrice;
    }

}
