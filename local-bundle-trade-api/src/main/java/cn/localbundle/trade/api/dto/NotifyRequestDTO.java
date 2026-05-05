package cn.localbundle.trade.api.dto;

import lombok.Data;

import java.util.List;

@Data
public class NotifyRequestDTO {

    /** 团队 ID。 */
    private String teamId;
    /** 外部交易单号列表。 */
    private List<String> outTradeNoList;
}
