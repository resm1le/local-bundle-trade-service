package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.CrowdTags;
import cn.localbundle.trade.infrastructure.dao.po.CrowdTagsJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * @create 2024-12-28 11:49
 */
@Mapper
public interface ICrowdTagsDao {

    void updateCrowdTagsStatistics(CrowdTags crowdTagsReq);

}

