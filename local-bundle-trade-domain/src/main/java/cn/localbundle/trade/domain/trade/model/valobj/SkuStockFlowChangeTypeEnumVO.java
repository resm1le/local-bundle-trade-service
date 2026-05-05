package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SkuStockFlowChangeTypeEnumVO {

    RESERVE("RESERVE"),
    CONFIRM("CONFIRM"),
    RELEASE("RELEASE"),
    REFUND_RESTOCK("REFUND_RESTOCK"),
    RECONCILE("RECONCILE");

    private final String code;

    public static SkuStockFlowChangeTypeEnumVO valueOfCode(String code) {
        for (SkuStockFlowChangeTypeEnumVO value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("unknown sku stock flow change type: " + code);
    }
}
