package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.PackagePlanPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface IPackagePlanDao {

    List<PackagePlanPO> queryPackagePlanList();

    PackagePlanPO queryValidPackagePlan(PackagePlanPO packagePlanReq);

    PackagePlanPO queryValidPackagePlanByActivityId(Long activityId);

    PackagePlanPO queryPackagePlanByActivityId(Long activityId);

}
