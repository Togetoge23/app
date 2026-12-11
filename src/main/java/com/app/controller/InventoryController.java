package com.app.controller;

import com.app.form.QuantityForm;
import com.app.service.SmartOrderSession;
import com.app.service.InventoryService;
import com.app.service.BusinessCalendarService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 在庫画面を表示し、現在庫、入荷予定、発注対象日の更新を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class InventoryController {
    private final SmartOrderSession session;
    private final InventoryService service;
    private final BusinessCalendarService calendar;
    private final SmartOrderChanges changes;

    public InventoryController(SmartOrderSession session, InventoryService service, BusinessCalendarService calendar, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.calendar = calendar;
        this.changes = changes;
    }

    @GetMapping("/")
    public String show(Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "inventory", session);
            var rows = service.rows();
            model.addAttribute("rows", rows);
            model.addAttribute("calendar", calendar.calendar());
            model.addAttribute("needed", rows.stream().filter(row -> row.getRecommended().signum() > 0).count());
            model.addAttribute("total", rows.stream().map(row -> row.amount())
                    .reduce(BigDecimal.ZERO, (sum, amount) -> sum.add(amount)));
        }
        return "index";
    }

    @PostMapping("/inventory/{field:stock|incoming}")
    public String quantity(@PathVariable String field, QuantityForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "inventory", flash, () -> service.quantity(field, form));
    }

    @PostMapping("/date")
    public String select(@RequestParam LocalDate date, @RequestParam(defaultValue = "inventory") String page, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, page.equals("calendar") ? "calendar" : "inventory", flash, () -> calendar.select(date));
    }
}
