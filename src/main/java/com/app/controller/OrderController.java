package com.app.controller;

import com.app.form.OrderForm;
import com.app.form.QuantityForm;
import com.app.service.SmartOrderSession;
import com.app.service.OrderService;
import java.math.BigDecimal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 仕入れ先ごとの発注内容を表示し、発注数の変更と発注確定を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class OrderController {
    private final SmartOrderSession session;
    private final OrderService service;
    private final SmartOrderChanges changes;

    public OrderController(SmartOrderSession session, OrderService service, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.changes = changes;
    }

    @GetMapping(value = "/", params = "page=orders")
    public String show(Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "orders", session);
            var rows = service.rows();
            model.addAttribute("total", rows.stream().map(row -> row.orderAmount())
                    .reduce(BigDecimal.ZERO, (sum, amount) -> sum.add(amount)));
            model.addAttribute("groups", service.groups(rows));
        }
        return "index";
    }

    @PostMapping("/orders")
    public String finish(OrderForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "orders", flash, () -> service.finish(form));
    }

    @PostMapping("/inventory/adjust")
    public String adjust(QuantityForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "orders", flash, () -> service.adjust(form));
    }
}
