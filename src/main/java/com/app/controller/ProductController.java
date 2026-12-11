package com.app.controller;

import com.app.form.ProductForm;
import com.app.service.SmartOrderSession;
import com.app.service.ProductService;
import com.app.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 商品一覧と編集フォームを表示し、商品の登録、更新、削除を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class ProductController {
    private final SmartOrderSession session;
    private final ProductService service;
    private final SupplierService suppliers;
    private final SmartOrderChanges changes;

    public ProductController(SmartOrderSession session, ProductService service, SupplierService suppliers, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.suppliers = suppliers;
        this.changes = changes;
    }

    @GetMapping(value = "/", params = "page=products")
    public String show(@RequestParam(required = false) String edit, Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "products", session);
            model.addAttribute("items", service.items());
            model.addAttribute("suppliers", suppliers.suppliers());
            if (!model.containsAttribute("productForm")) {
                model.addAttribute("productForm", edit == null ? ProductForm.empty() : ProductForm.from(service.product(edit)));
            }
        }
        return "index";
    }

    @PostMapping("/products")
    public String saveProduct(ProductForm form, BindingResult binding, @RequestParam long version, RedirectAttributes flash) {
        if (binding.hasErrors()) {
            flash.addFlashAttribute("message", "数量・金額の入力形式を確認してください。");
            flash.addFlashAttribute("productForm", form);
            return SmartOrderChanges.redirect("products", flash);
        }
        try {
            session.change(version, () -> service.save(form));
            flash.addFlashAttribute("message", "商品を保存しました。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("productForm", form);
            flash.addFlashAttribute("message", e.getMessage());
        }
        return SmartOrderChanges.redirect("products", flash);
    }

    @PostMapping("/products/delete")
    public String deleteProduct(@RequestParam String id, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "products", flash, () -> service.remove(id));
    }
}
