package cn.localbundle.trade.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RetryNotifyTaskRequestDTO implements Serializable {

    private static final long serialVersionUID = 5922095085571940011L;

    private String uuid;
    private String teamId;

}

