package com.app.dto;

import com.app.domain.Supplier;
import java.math.BigDecimal;
import java.util.List;

/**
 * 同じ仕入れ先に対する商品一覧と発注内容を画面に渡します。
 *
 * @author Toge23
 */
public final class OrderGroup {
    /** 発注先 */
    private final Supplier supplier;

    /** 発注数を表示する商品行 */
    private final List<InventoryRow> rows;

    /** 発注の合計金額（円） */
    private final BigDecimal total;

    /** 仕入れ先への発注文 */
    private final String message;

    /** 発注数が正の商品があるかどうか */
    private final boolean orderable;

    public OrderGroup(
            Supplier supplier,
            List<InventoryRow> rows,
            BigDecimal total,
            String message,
            boolean orderable) {
        this.supplier = supplier;
        this.rows = rows;
        this.total = total;
        this.message = message;
        this.orderable = orderable;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public List<InventoryRow> getRows() {
        return rows;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getMessage() {
        return message;
    }

    public boolean isOrderable() {
        return orderable;
    }
}
