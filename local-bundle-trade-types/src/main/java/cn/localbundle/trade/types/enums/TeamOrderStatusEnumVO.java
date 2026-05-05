package cn.localbundle.trade.types.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum TeamOrderStatusEnumVO {

    PROGRESS(0, "进行中"),
    COMPLETE(1, "已完成"),
    FAIL(2, "失败"),
    COMPLETE_FAIL(3, "已完成-含退款"),
    ;

    private Integer code;
    private String info;

    public static TeamOrderStatusEnumVO valueOf(Integer code) {
        switch (code) {
            case 0:
                return PROGRESS;
            case 1:
                return COMPLETE;
            case 2:
                return FAIL;
            case 3:
                return COMPLETE_FAIL;
        }
        throw new RuntimeException("err code not exist!");
    }
}
