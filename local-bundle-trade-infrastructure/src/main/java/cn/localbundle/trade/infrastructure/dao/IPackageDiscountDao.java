package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.PackageDiscountPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IPackageDiscountDao {

    List<PackageDiscountPO> queryPackageDiscountList();

    PackageDiscountPO queryPackageDiscountByDiscountId(String discountId);

}
