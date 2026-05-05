package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.SkuStockPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ISkuStockDao {

    SkuStockPO querySkuStock(SkuStockPO request);

    List<SkuStockPO> queryAvailableSkuStockList();

    int reserveStock(SkuStockPO request);

    int confirmStock(SkuStockPO request);

    int releaseReservedStock(SkuStockPO request);

    int refundRestock(SkuStockPO request);

    int reconcileAvailableStock(SkuStockPO request);
}
