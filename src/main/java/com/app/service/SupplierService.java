package com.app.service;

import com.app.domain.Product;
import com.app.domain.Supplier;
import com.app.form.SupplierForm;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;

/**
 * 仕入れ先の一覧を作成し、連絡先と発注設定を登録します。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class SupplierService {
    private final SmartOrderSession session;

    public SupplierService(SmartOrderSession session) {
        this.session = session;
    }

    static List<Supplier> defaults() {
        return List.of(new Supplier("たのめーる", "Web", "https://www.tanomail.com/", "", "", ""),
                new Supplier("カクヤス", "Web", "https://navi-online.kakuyasu.co.jp/", "", "", ""));
    }

    public Map<String, Supplier> suppliers() {
        Map<String, Supplier> all = new LinkedHashMap<>(session.vendors);
        for (Product p : session.products.values())
            all.putIfAbsent(p.getVendor(), new Supplier(p.getVendor(), "", "", "", "", ""));
        return all;
    }

    static Supplier checked(Supplier v) {
        return new Supplier(required(v.getName()), v.getMethod(), website(v.getUrl()), v.getEmail(), v.getPhone(), v.getCutoff());
    }

    public void save(SupplierForm f) {
        Supplier v = checked(new Supplier(f.getName(), f.getMethod(), f.getUrl(), f.getEmail(), f.getPhone(), f.getCutoff()));
        session.vendors.put(v.getName(), v);
    }
}
