package cn.localbundle.trade.api.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
public class QueryNotifyTaskResponseDTO implements Serializable {

    private static final long serialVersionUID = 1792009305174403367L;

    private Long activityId;
    private String teamId;
    private String notifyCategory;
    private String notifyType;
    private String notifyMQ;
    private String notifyUrl;
    private Integer notifyCount;
    private Integer notifyStatus;
    private String parameterJson;
    private String uuid;
    private Date createTime;
    private Date updateTime;

}

