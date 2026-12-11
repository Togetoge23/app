package com.app.controller;

import com.app.domain.Supplier;
import com.app.form.SupplierForm;
import com.app.service.SmartOrderSession;
import com.app.service.SupplierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 仕入れ先一覧を表示し、仕入れ先の登録と更新を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class SupplierController {
    private final SmartOrderSession session;
    private final SupplierService service;
    private final SmartOrderChanges changes;

    public SupplierController(SmartOrderSession session, SupplierService service, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.changes = changes;
    }

    @GetMapping(value = "/", params = "page=suppliers")
    public String show(@RequestParam(required = false) String edit, Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "suppliers", session);
            var suppliers = service.suppliers();
            model.addAttribute("suppliers", suppliers);
            model.addAttribute("supplier", suppliers.getOrDefault(edit, new Supplier("", "Web", "", "", "", "")));
        }
        return "index";
    }

    @PostMapping("/suppliers")
    public String saveSupplier(SupplierForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "suppliers", flash, () -> service.save(form));
    }
}
