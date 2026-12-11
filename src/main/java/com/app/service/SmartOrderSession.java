package com.app.service;

import com.app.domain.BusinessCalendar;
import com.app.domain.Order;
import com.app.domain.Product;
import com.app.domain.Supplier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import static java.math.BigDecimal.*;

// Requests lock this session instance while reading or changing shared order data.
/**
 * セッション内で商品、仕入れ先、発注、営業設定を共有し、同時更新を制御します。
 *
 * @author Toge23
 */
@Component
@SessionScope(proxyMode = ScopedProxyMode.NO)
public class SmartOrderSession {
    final Map<String, Product> products = new LinkedHashMap<>();
    final Map<String, Supplier> vendors = new LinkedHashMap<>();
    final List<Order> history = new ArrayList<>();
    final Map<String, BigDecimal> adjustments = new HashMap<>();
    BusinessCalendar calendar = BusinessCalendar.defaults();
    LocalDate date = LocalDate.now();
    private long version;

    public SmartOrderSession() {
        seed("sample0", "牛カルビ", "精肉店", 1800, 2, 8, 1);
        seed("sample1", "豚バラ", "精肉店", 950, 3, 5, 1);
        seed("sample2", "白米", "米穀店", 650, 10, 10, 5);
        seed("sample3", "玉ねぎ", "青果店", 300, 2, 5, 1);
        SupplierService.defaults().forEach(v -> vendors.put(v.getName(), v));
    }

    private void seed(String id, String name, String vendor, int price, int stock, int target, int lot) {
        products.put(id, new Product(id, name, vendor, "kg", valueOf(price), valueOf(stock),
                valueOf(target), valueOf(lot), ZERO, false, "食材", "", ""));
    }

    public long version() { return version; }

    public LocalDate date() { return date; }

    public synchronized void change(long expected, Runnable action) {
        if (expected != version) {
            throw new IllegalArgumentException("画面が更新されています。内容を確認してもう一度操作してください。");
        }
        action.run();
        version++;
    }
}
