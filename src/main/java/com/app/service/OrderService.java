package com.app.service;

import com.app.domain.Order;
import com.app.dto.InventoryRow;
import com.app.dto.OrderGroup;
import com.app.form.OrderForm;
import com.app.form.QuantityForm;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;
import static java.math.BigDecimal.*;

/**
 * 仕入れ先ごとの発注内容を組み立て、発注数の調整と確定処理を行います。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class OrderService {
    private final SmartOrderSession session;
    private final InventoryService inventory;
    private final SupplierService supplierService;
    private final ProductService productService;

    public OrderService(SmartOrderSession session, InventoryService inventory, SupplierService supplierService, ProductService productService) {
        this.session = session;
        this.inventory = inventory;
        this.supplierService = supplierService;
        this.productService = productService;
    }

    public List<InventoryRow> rows() {
        return inventory.rows();
    }

    public void adjust(QuantityForm form) {
        var product = productService.product(form.getId());
        session.adjustments.put(product.getId(), number(form.getQuantity()));
    }

    public List<OrderGroup> groups(List<InventoryRow> rows) {
        Map<String,List<InventoryRow>> grouped = new LinkedHashMap<>();
        rows.forEach(r -> grouped.computeIfAbsent(r.getProduct().getVendor(), k -> new ArrayList<>()).add(r));
        var suppliers = supplierService.suppliers();
        return grouped.entrySet().stream().map(entry -> {
            StringBuilder message = new StringBuilder(entry.getKey()).append(" 様\n以下の発注をお願いいたします。");
            boolean orderable = false;
            for (var r : entry.getValue()) {
                if (r.getActual().signum() == 0) continue;
                orderable = true;
                var p = r.getProduct();
                message.append("\n").append(p.getName());
                if (!p.getCode().isBlank()) message.append(" (").append(p.getCode()).append(")");
                message.append("：").append(r.getActual().stripTrailingZeros().toPlainString()).append(" ").append(p.getUnit());
            }
            var total = entry.getValue().stream().map(row -> row.orderAmount())
                    .reduce(ZERO, (sum, amount) -> sum.add(amount));
            return new OrderGroup(suppliers.get(entry.getKey()), entry.getValue(), total, message.toString(), orderable);
        }).toList();
    }

    public void finish(OrderForm form) {
        require(form.getDelivery() != null, "納品予定日を入力してください。");
        var rows = rows().stream().filter(r -> r.getProduct().getVendor().equals(form.getVendor()) && r.getActual().signum() > 0).toList();
        require(!rows.isEmpty(), "発注する商品がありません。");
        var lines = rows.stream().map(r -> new Order.Line(r.getProduct().getId(), r.getProduct().getName(),
                r.getProduct().getUnit(), r.getActual(), ZERO)).toList();
        var total = rows.stream().map(row -> row.orderAmount())
                .reduce(ZERO, (sum, amount) -> sum.add(amount));
        Instant now = Instant.now();
        while (hasDate(now)) now = now.plusNanos(1);
        session.history.add(new Order(now, form.getDelivery(), total, lines));
        for (var r : rows) {
            var p = r.getProduct();
            session.products.put(p.getId(), p.inventory(p.getStock(), p.getIncoming().add(r.getActual())));
            session.adjustments.remove(p.getId());
        }
    }

    private boolean hasDate(Instant date) { return session.history.stream().anyMatch(h -> h.getDate().equals(date)); }
}
