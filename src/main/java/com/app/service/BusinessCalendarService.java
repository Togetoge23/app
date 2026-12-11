package com.app.service;

import com.app.domain.BusinessCalendar;
import com.app.form.SalesForm;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;
import static java.math.BigDecimal.*;

/**
 * 発注対象日、営業日、曜日別の定休日、売上見込みを管理します。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class BusinessCalendarService {
    private final SmartOrderSession session;

    public BusinessCalendarService(SmartOrderSession session) {
        this.session = session;
    }

    public BusinessCalendar calendar() { return session.calendar; }

    public void select(LocalDate selected) {
        if (selected == null) throw new IllegalArgumentException("対象日を入力してください。");
        session.date = selected;
        session.adjustments.clear();
    }

    private void replaceDays(Map<LocalDate,BusinessCalendar.Day> days, Set<Integer> closed) {
        session.calendar = new BusinessCalendar(Set.copyOf(closed), Map.copyOf(days), session.calendar.getBaseSales(), session.calendar.getSafety());
    }

    private void setOpen(Map<LocalDate,BusinessCalendar.Day> days, LocalDate day, Boolean open) {
        var old = session.calendar.day(day);
        days.put(day, new BusinessCalendar.Day(open, old.getSales(), old.getNote()));
    }

    public void toggle(LocalDate day) {
        var days = new HashMap<>(session.calendar.getDays());
        setOpen(days, day, !session.calendar.open(day));
        replaceDays(days, session.calendar.getClosed());
    }

    public void week(int weekday, boolean closed) {
        require(weekday >= 0 && weekday <= 6, "曜日が不正です。");
        var days = new HashMap<>(session.calendar.getDays());
        var weekly = new HashSet<>(session.calendar.getClosed());
        if (closed) weekly.add(weekday); else weekly.remove(weekday);
        for (LocalDate key : session.calendar.getDays().keySet())
            if (key.getDayOfWeek().getValue() % 7 == weekday) setOpen(days, key, null);
        replaceDays(days, weekly);
    }

    public void openMonth(YearMonth month) {
        var days = new HashMap<>(session.calendar.getDays());
        for (int i = 1; i <= month.lengthOfMonth(); i++) setOpen(days, month.atDay(i), true);
        replaceDays(days, session.calendar.getClosed());
    }

    public void sales(SalesForm f) {
        positive(f.getBase());
        require(number(f.getSafety()).compareTo(valueOf(100)) <= 0, "予備在庫は100%までです。");
        if (f.getSales() != null) number(f.getSales());
        select(f.getDate());
        var days = new HashMap<>(session.calendar.getDays());
        days.put(session.date, new BusinessCalendar.Day(session.calendar.day(session.date).getOpen(), f.getSales(), f.getNote()));
        session.calendar = new BusinessCalendar(session.calendar.getClosed(), Map.copyOf(days), f.getBase(), f.getSafety());
    }
}
