package com.app.form;

import java.math.BigDecimal;
import java.time.Instant;
/**
 * 発注明細に対する今回の納品数量を受け取ります。
 *
 * @author Toge23
 */
public final class ReceiptForm {
    /** 対象の発注を特定する確定日時 */
    private Instant order;

    /** 明細の位置（先頭が 0） */
    private int line;

    /** 今回の納品数量 */
    private BigDecimal quantity;

    public Instant getOrder() {
        return order;
    }

    public void setOrder(Instant order) {
        this.order = order;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line = line;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }
}
