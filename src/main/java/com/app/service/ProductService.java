package com.app.service;

import com.app.domain.Product;
import com.app.form.ProductForm;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;
import static java.math.BigDecimal.*;

/**
 * 商品データの取得、登録、更新、削除と入力内容の検証を行います。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class ProductService {
    private final SmartOrderSession session;

    public ProductService(SmartOrderSession session) {
        this.session = session;
    }

    public List<Product> items() {
        return List.copyOf(session.products.values());
    }

    public Product product(String id) {
        Product p = session.products.get(id);
        if (p == null) throw new IllegalArgumentException("商品が見つかりません。");
        return p;
    }

    static Product checked(String id, ProductForm f) {
        return new Product(required(id), required(f.getName()), required(f.getVendor()),
                f.getUnit() == null || f.getUnit().isBlank() ? "個" : f.getUnit().strip(),
                number(Objects.requireNonNullElse(f.getPrice(), ZERO)), number(Objects.requireNonNullElse(f.getStock(), ZERO)),
                number(Objects.requireNonNullElse(f.getTarget(), ZERO)), positive(Objects.requireNonNullElse(f.getLot(), ONE)),
                number(Objects.requireNonNullElse(f.getIncoming(), ZERO)), f.isFixed(),
                Objects.requireNonNullElse(f.getCategory(), "食材"), website(f.getUrl()), Objects.toString(f.getCode(), ""));
    }

    public void save(ProductForm form) {
        String id = form.getId() == null || form.getId().isBlank()
                ? UUID.randomUUID().toString() : product(form.getId()).getId();
        session.products.put(id, checked(id, form));
        session.adjustments.remove(id);
    }

    public void remove(String id) {
        session.products.remove(product(id).getId());
        session.adjustments.remove(id);
    }
}
