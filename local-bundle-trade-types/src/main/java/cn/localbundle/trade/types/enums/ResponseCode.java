package cn.localbundle.trade.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ResponseCode {

    SUCCESS("0000", "成功"),
    UN_ERROR("0001", "系统异常"),
    ILLEGAL_PARAMETER("0002", "非法参数"),
    INDEX_EXCEPTION("0003", "唯一索引冲突"),
    UPDATE_ZERO("0004", "更新记录数为 0"),
    HTTP_EXCEPTION("0005", "HTTP 调用异常"),
    RATE_LIMITER("0006", "请求被限流"),

    E0001("E0001", "未查询到可用的套餐活动配置"),
    E0002("E0002", "活动试算链路执行失败"),
    E0003("E0003", "交易降级开关已开启"),
    E0004("E0004", "交易切量校验未通过"),
    E0005("E0005", "组队锁单失败，记录更新为 0"),
    E0006("E0006", "组队人数已满，无法继续锁单"),
    E0007("E0007", "当前用户不满足参与条件"),
    E0008("E0008", "组队库存不足"),

    E0101("E0101", "套餐方案未生效"),
    E0102("E0102", "不在套餐方案有效时间内"),
    E0103("E0103", "当前用户参与次数已达上限"),
    E0104("E0104", "外部交易单号不存在或订单已退款"),
    E0105("E0105", "渠道黑名单拦截"),
    E0106("E0106", "交易时间不在有效时间范围内"),

    E0107("E0107", "SKU 搴撳瓨涓嶈冻"),

    ;

    private String code;
    private String info;
}
