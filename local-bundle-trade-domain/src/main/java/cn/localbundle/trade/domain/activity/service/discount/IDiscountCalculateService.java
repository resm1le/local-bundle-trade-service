package cn.localbundle.trade.domain.activity.service.discount;

import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;

import java.math.BigDecimal;

public interface IDiscountCalculateService {

    /**
     * 计算优惠价格。
     *
     * @param userId 用户 ID
     * @param originalPrice 商品原始价格
     * @param packageDiscount 优惠配置
     * @return 商品优惠后的价格
     */
    BigDecimal calculate(String userId, BigDecimal originalPrice, PackagePlanDiscountVO.PackageDiscount packageDiscount);
}
