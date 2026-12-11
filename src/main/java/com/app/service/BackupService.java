package com.app.service;

import com.app.domain.BusinessCalendar;
import com.app.domain.Order;
import com.app.domain.Product;
import com.app.domain.Supplier;
import com.app.dto.BackupDto;
import com.app.form.ProductForm;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;
import static java.math.BigDecimal.*;

/**
 * セッション内のデータをバックアップにまとめ、検証済みのデータから復元します。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class BackupService {
    private final SmartOrderSession session;

    public BackupService(SmartOrderSession session) {
        this.session = session;
    }

    public BackupDto backup() {
        return new BackupDto(List.copyOf(session.products.values()), List.copyOf(session.history),
                List.copyOf(session.vendors.values()), session.calendar);
    }

    public void restore(BackupDto b) {
        if (b == null || b.getItems() == null || b.getHistory() == null) {
            throw new IllegalArgumentException("バックアップ形式が正しくありません。");
        }
        Map<String, Product> restored = new LinkedHashMap<>();
        for (var p : b.getItems()) {
            number(p.getStock());
            number(p.getIncoming());
            number(p.getTarget());
            positive(p.getLot());
            number(p.getPrice());
            require(restored.put(p.getId(), ProductService.checked(p.getId(), ProductForm.from(p))) == null, "商品IDが重複しています。");
        }
        Map<String, Supplier> suppliers = new LinkedHashMap<>();
        for (var v : Objects.requireNonNullElse(b.getVendors(), SupplierService.defaults())) {
            var valid = SupplierService.checked(v);
            suppliers.put(valid.getName(), valid);
        }
        var c = Objects.requireNonNullElseGet(b.getCalendar(), BusinessCalendar::defaults);
        positive(c.getBaseSales());
        require(number(c.getSafety()).compareTo(valueOf(100)) <= 0 && c.getClosed().stream().allMatch(i -> i >= 0 && i <= 6),
                "カレンダー設定が不正です。");
        for (var day : c.getDays().values()) if (day.getSales() != null) number(day.getSales());
        var dates = new HashSet<Instant>();
        for (Order order : b.getHistory()) {
            require(order.getDate() != null && dates.add(order.getDate()), "発注日時が不正です。");
            number(order.getTotal());
            for (var line : order.getItems()) {
                required(line.getId()); required(line.getName()); required(line.getUnit());
                require(number(line.getReceived()).compareTo(number(line.getQuantity())) <= 0, "納品数量が不正です。");
            }
        }
        session.products.clear();
        session.products.putAll(restored);
        session.vendors.clear();
        session.vendors.putAll(suppliers);
        session.history.clear();
        session.history.addAll(b.getHistory());
        session.calendar = c;
        session.adjustments.clear();
    }
}
