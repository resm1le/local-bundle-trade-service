package cn.localbundle.trade.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class QueryNotifyTaskRequestDTO implements Serializable {

    private static final long serialVersionUID = 6702967552858179906L;

    private String teamId;
    private Integer notifyStatus;
    private String notifyCategory;

}

