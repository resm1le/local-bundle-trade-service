package cn.localbundle.trade.domain.trade.model.aggregate;

import cn.localbundle.trade.domain.trade.model.entity.PayActivityEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayDiscountEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @create 
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TeamOrderAggregate {

    /** 鐢ㄦ埛瀹炰綋瀵硅薄 */
    private UserEntity userEntity;
    /** 鏀粯娲诲姩瀹炰綋瀵硅薄 */
    private PayActivityEntity payActivityEntity;
    /** 鏀粯浼樻儬瀹炰綋瀵硅薄 */
    private PayDiscountEntity payDiscountEntity;
    /** 宸插弬涓庢嫾鍥㈤噺 */
    private Integer userTakeOrderCount;
    private String skuReservationId;

}

