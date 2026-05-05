package cn.localbundle.trade.domain.trade.model.valobj;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SkuStockReservationStatusEnumVO {

    RESERVED("RESERVED"),
    CONFIRMED("CONFIRMED"),
    RELEASED("RELEASED"),
    REPAIRING("REPAIRING"),
    ERROR("ERROR");

    private final String code;

    public static SkuStockReservationStatusEnumVO valueOfCode(String code) {
        for (SkuStockReservationStatusEnumVO value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("unknown sku stock reservation status: " + code);
    }
}
