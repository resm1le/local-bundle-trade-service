package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.SkuStockFlowPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ISkuStockFlowDao {

    void insert(SkuStockFlowPO request);
}
