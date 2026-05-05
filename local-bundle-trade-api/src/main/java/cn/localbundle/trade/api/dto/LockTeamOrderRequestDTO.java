package cn.localbundle.trade.api.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class LockTeamOrderRequestDTO {

    @NotBlank(message = "userId must not be blank")
    private String userId;

    private String teamId;

    @NotNull(message = "activityId must not be null")
    private Long activityId;

    @NotBlank(message = "goodsId must not be blank")
    private String goodsId;

    @NotBlank(message = "source must not be blank")
    private String source;

    @NotBlank(message = "channel must not be blank")
    private String channel;

    @NotBlank(message = "outTradeNo must not be blank")
    @Size(max = 12, message = "outTradeNo length must be <= 12")
    private String outTradeNo;

    private NotifyConfigVO notifyConfigVO;

    public void setNotifyUrl(String url) {
        NotifyConfigVO notifyConfigVO = new NotifyConfigVO();
        notifyConfigVO.setNotifyType("HTTP");
        notifyConfigVO.setNotifyUrl(url);
        this.notifyConfigVO = notifyConfigVO;
    }

    public void setNotifyMQ() {
        NotifyConfigVO notifyConfigVO = new NotifyConfigVO();
        notifyConfigVO.setNotifyType("MQ");
        this.notifyConfigVO = notifyConfigVO;
    }

    @Data
    public static class NotifyConfigVO {
        private String notifyType;
        private String notifyMQ;
        private String notifyUrl;
    }

}


