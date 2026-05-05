package cn.localbundle.trade.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundTeamOrderRequestDTO {

    @NotBlank(message = "userId must not be blank")
    private String userId;

    @NotBlank(message = "outTradeNo must not be blank")
    @Size(max = 12, message = "outTradeNo length must be <= 12")
    private String outTradeNo;

    @NotBlank(message = "source must not be blank")
    private String source;

    @NotBlank(message = "channel must not be blank")
    private String channel;

}


