package cn.localbundle.trade.api.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
public class SettleTeamOrderRequestDTO {

    @NotBlank(message = "source must not be blank")
    private String source;

    @NotBlank(message = "channel must not be blank")
    private String channel;

    @NotBlank(message = "userId must not be blank")
    private String userId;

    @NotBlank(message = "outTradeNo must not be blank")
    @Size(max = 12, message = "outTradeNo length must be <= 12")
    private String outTradeNo;

    @NotNull(message = "outTradeTime must not be null")
    private Date outTradeTime;

}


