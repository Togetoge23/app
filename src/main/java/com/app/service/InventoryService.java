package com.app.service;

import com.app.domain.Product;
import com.app.dto.InventoryRow;
import com.app.form.QuantityForm;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;
import static java.math.BigDecimal.*;

/**
 * 現在庫と入荷予定数を更新し、商品ごとの目標在庫と推奨発注数を計算します。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class InventoryService {
    private final SmartOrderSession session;
    private final ProductService products;

    public InventoryService(SmartOrderSession session, ProductService products) {
        this.session = session;
        this.products = products;
    }

    public void quantity(String field, QuantityForm f) {
        Product p = products.product(f.getId());
        BigDecimal n = number(f.getQuantity());
        switch (field) {
            case "stock" -> session.products.put(p.getId(), p.inventory(n, p.getIncoming()));
            case "incoming" -> session.products.put(p.getId(), p.inventory(p.getStock(), n));
            default -> throw new IllegalArgumentException("更新項目が不正です。");
        }
        session.adjustments.remove(p.getId());
    }

    private InventoryRow row(Product p) {
        var calendar = session.calendar;
        var date = session.date;
        BigDecimal numerator = p.getTarget(), divisor = ONE;
        if (!calendar.open(date)) numerator = ZERO;
        else if (!p.isFixed()) {
            numerator = numerator.multiply(calendar.forecast(date)).multiply(ONE.add(calendar.getSafety().movePointLeft(2)));
            divisor = calendar.getBaseSales();
        }
        BigDecimal shortage = numerator.subtract(p.getStock().add(p.getIncoming()).multiply(divisor)).max(ZERO);
        BigDecimal qty = shortage.divide(divisor.multiply(p.getLot()), 0, RoundingMode.CEILING).multiply(p.getLot());
        return new InventoryRow(p, numerator.divide(divisor, 6, RoundingMode.HALF_UP).stripTrailingZeros(),
                qty, session.adjustments.getOrDefault(p.getId(), qty));
    }

    public List<InventoryRow> rows() { return session.products.values().stream().map(product -> row(product)).toList(); }
}
