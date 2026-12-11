package com.app.controller;

import com.app.form.ReceiptForm;
import com.app.service.SmartOrderSession;
import com.app.service.OrderHistoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 発注履歴を表示し、納品数量の登録を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class OrderHistoryController {
    private final SmartOrderSession session;
    private final OrderHistoryService service;
    private final SmartOrderChanges changes;

    public OrderHistoryController(SmartOrderSession session, OrderHistoryService service, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.changes = changes;
    }

    @GetMapping(value = "/", params = "page=history")
    public String show(Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "history", session);
            model.addAttribute("history", service.history().reversed());
        }
        return "index";
    }

    @PostMapping("/history/receive")
    public String receive(ReceiptForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "history", flash, () -> service.receive(form));
    }
}
