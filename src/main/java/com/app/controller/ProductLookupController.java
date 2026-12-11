package com.app.controller;

import com.app.dto.ProductInfo;
import com.app.form.ProductLookupForm;
import com.app.service.ProductLookupService;
import com.app.service.SmartOrderSession;
import com.app.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.RequestScope;

/**
 * 商品ページの URL と構造化データを受け取り、画面入力用の商品情報を返します。
 *
 * @author Toge23
 */
@RestController
@RequestScope
public class ProductLookupController {
    private final ProductLookupService lookup;
    private final SmartOrderSession session;
    private final SupplierService suppliers;

    public ProductLookupController(ProductLookupService lookup, SmartOrderSession session, SupplierService suppliers) {
        this.lookup = lookup;
        this.session = session;
        this.suppliers = suppliers;
    }

    @PostMapping("/products/lookup")
    public ResponseEntity<ProductInfo> lookup(@RequestBody ProductLookupForm form) {
        try {
            synchronized (session) {
                return ResponseEntity.ok(lookup.lookup(form, suppliers.suppliers().values()));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
