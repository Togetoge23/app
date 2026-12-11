package com.app.controller;

import com.app.form.SalesForm;
import com.app.service.SmartOrderSession;
import com.app.service.BusinessCalendarService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 営業カレンダーを表示し、営業日と売上見込みの設定を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class BusinessCalendarController {
    private final SmartOrderSession session;
    private final BusinessCalendarService service;
    private final SmartOrderChanges changes;

    public BusinessCalendarController(SmartOrderSession session, BusinessCalendarService service, SmartOrderChanges changes) {
        this.session = session;
        this.service = service;
        this.changes = changes;
    }

    @GetMapping(value = "/", params = "page=calendar")
    public String show(@RequestParam(required = false) YearMonth month, Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "calendar", session);
            var current = month == null ? YearMonth.from(session.date()) : month;
            var days = current.atDay(1).datesUntil(current.atEndOfMonth().plusDays(1)).toList();
            var calendar = service.calendar();
            model.addAttribute("month", current);
            model.addAttribute("days", days);
            model.addAttribute("blanks", Collections.nCopies(current.atDay(1).getDayOfWeek().getValue() % 7, ""));
            model.addAttribute("weekdays", List.of("日", "月", "火", "水", "木", "金", "土"));
            model.addAttribute("openCount", days.stream().filter(day -> calendar.open(day)).count());
            model.addAttribute("calendar", calendar);
        }
        return "index";
    }

    @PostMapping("/calendar/sales")
    public String sales(SalesForm form, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "calendar", flash, () -> service.sales(form));
    }

    @PostMapping("/calendar/toggle")
    public String toggle(@RequestParam LocalDate day, @RequestParam long version, RedirectAttributes flash) {
        flash.addAttribute("month", YearMonth.from(day));
        return changes.apply(version, "calendar", flash, () -> service.toggle(day));
    }

    @PostMapping("/calendar/week")
    public String weekly(@RequestParam int weekday, @RequestParam(defaultValue = "false") boolean closed, @RequestParam YearMonth month, @RequestParam long version, RedirectAttributes flash) {
        flash.addAttribute("month", month);
        return changes.apply(version, "calendar", flash, () -> service.week(weekday, closed));
    }

    @PostMapping("/calendar/open")
    public String open(@RequestParam YearMonth month, @RequestParam long version, RedirectAttributes flash) {
        flash.addAttribute("month", month);
        return changes.apply(version, "calendar", flash, () -> service.openMonth(month));
    }
}
