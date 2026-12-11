package com.app.form;

import java.math.BigDecimal;
/**
 * 商品ごとの在庫数、入荷予定数、発注数の変更を受け取ります。
 *
 * @author Toge23
 */
public final class QuantityForm {
    /** 対象の商品 ID */
    private String id;

    /** 変更後の数量 */
    private BigDecimal quantity;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
}
