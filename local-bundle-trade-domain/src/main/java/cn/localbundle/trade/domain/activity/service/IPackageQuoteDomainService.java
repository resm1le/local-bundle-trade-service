package cn.localbundle.trade.domain.activity.service;

import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.activity.model.valobj.TeamStatisticVO;

import java.util.List;

public interface IPackageQuoteDomainService {

    PackageQuoteEntity previewQuote(PackageQuoteRequestEntity marketProductEntity) throws Exception;

    /**
     * 查询进行中的团队订单明细。
     *
     * @param activityId 活动 ID
     * @param userId 用户 ID
     * @param ownerCount 当前用户创建的团队数量
     * @param randomCount 随机补充的团队数量
     * @return 团队订单明细列表
     */
    List<UserTeamOrderDetailEntity> queryInProgressTeamOrderDetailList(Long activityId, String userId, Integer ownerCount, Integer randomCount);

    /**
     * 查询活动维度的团队统计信息。
     *
     * @param activityId 活动 ID
     * @return 团队统计结果
     */
    TeamStatisticVO queryTeamStatisticByActivityId(Long activityId);
}
