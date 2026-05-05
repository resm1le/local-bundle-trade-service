package cn.localbundle.trade.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @create 2025-02-02 16:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettleTeamOrderResponseDTO {

    /** 閻劍鍩汭D */
    private String userId;
    /** 閹风厧宕熺紒鍕ЕID */
    private String teamId;
    /** 濞茶濮㊣D */
    private Long activityId;
    /** 婢舵牠鍎存禍銈嗘閸楁洖褰?*/
    private String outTradeNo;

}


