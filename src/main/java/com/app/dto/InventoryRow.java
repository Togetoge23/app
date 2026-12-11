package com.app.dto;

import com.app.domain.Product;
import java.math.BigDecimal;

/**
 * 商品ごとの調整後在庫目標と推奨・実際の発注数を画面に渡します。
 *
 * @author Toge23
 */
public final class InventoryRow {
    /** 対象商品 */
    private final Product product;

    /** 調整後の目標在庫 */
    private final BigDecimal target;

    /** 推奨発注数 */
    private final BigDecimal recommended;

    /** 数量の変更を反映した発注数 */
    private final BigDecimal actual;

    public InventoryRow(
            Product product,
            BigDecimal target,
            BigDecimal recommended,
            BigDecimal actual) {
        this.product = product;
        this.target = target;
        this.recommended = recommended;
        this.actual = actual;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getTarget() {
        return target;
    }

    public BigDecimal getRecommended() {
        return recommended;
    }

    public BigDecimal getActual() {
        return actual;
    }

    public BigDecimal amount() { return product.getPrice().multiply(recommended); }
    public BigDecimal orderAmount() { return product.getPrice().multiply(actual); }
}
