package cn.localbundle.trade.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundTeamOrderResponseDTO {

    /** 用户 ID。 */
    private String userId;

    /** 订单 ID。 */
    private String orderId;

    /** 团队 ID。 */
    private String teamId;

    /** 退款结果编码。 */
    private String code;

    /** 退款结果描述。 */
    private String info;
}
