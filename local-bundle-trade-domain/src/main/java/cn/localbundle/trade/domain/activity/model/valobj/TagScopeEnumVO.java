package cn.localbundle.trade.domain.activity.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum TagScopeEnumVO {

    VISIBLE(true, false, "仅控制展示"),
    ENABLE(true, false, "控制展示与参与");

    private Boolean allow;
    private Boolean refuse;
    private String desc;

}
