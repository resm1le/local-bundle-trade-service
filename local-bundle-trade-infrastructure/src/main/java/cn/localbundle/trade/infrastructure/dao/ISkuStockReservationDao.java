package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.SkuStockReservationPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ISkuStockReservationDao {

    void insert(SkuStockReservationPO request);

    SkuStockReservationPO queryByReservationId(String reservationId);

    List<SkuStockReservationPO> queryByStatuses(List<String> statuses);

    Integer queryRepairingCount();

    int updateToConfirmed(SkuStockReservationPO request);

    int updateToReleasedFromReserved(SkuStockReservationPO request);

    int updateToReleasedFromConfirmed(SkuStockReservationPO request);

    int updateStatus(SkuStockReservationPO request);

    int updateOrderBinding(SkuStockReservationPO request);
}
