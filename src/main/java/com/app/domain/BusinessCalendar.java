package com.app.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

/**
 * 曜日ごとの定休日、日別設定、売上予測の基準値を保持します。
 *
 * @author Toge23
 */
public final class BusinessCalendar {
    /** 定休日の曜日番号（日曜日が 0） */
    private final Set<Integer> closed;

    /** 日付ごとの営業・売上設定 */
    private final Map<LocalDate, Day> days;

    /** 通常の売上額（円） */
    private final BigDecimal baseSales;

    /** 予備在庫率（%） */
    private final BigDecimal safety;

    @JsonCreator
    public BusinessCalendar(
            @JsonProperty("closed") Set<Integer> closed,
            @JsonProperty("days") Map<LocalDate, Day> days,
            @JsonProperty("baseSales") BigDecimal baseSales,
            @JsonProperty("safety") BigDecimal safety) {
        this.closed = closed;
        this.days = days;
        this.baseSales = baseSales;
        this.safety = safety;
    }

    public Set<Integer> getClosed() {
        return closed;
    }

    public Map<LocalDate, Day> getDays() {
        return days;
    }

    public BigDecimal getBaseSales() {
        return baseSales;
    }

    public BigDecimal getSafety() {
        return safety;
    }

    /**
     * 特定の日付に適用する営業状態と売上見込みを保持します。
     *
     * @author Toge23
     */
    public static final class Day {
        /** 営業するかどうか。未設定なら曜日別の設定を使います。 */
        private final Boolean open;

        /** 売上見込み額（円）。未設定なら通常売上を使います。 */
        private final BigDecimal sales;

        /** 日付に紐づくメモ */
        private final String note;

        @JsonCreator
        public Day(
                @JsonProperty("open") Boolean open,
                @JsonProperty("sales") BigDecimal sales,
                @JsonProperty("note") String note) {
            this.open = open;
            this.sales = sales;
            this.note = note;
        }

        public Boolean getOpen() {
            return open;
        }

        public BigDecimal getSales() {
            return sales;
        }

        public String getNote() {
            return note;
        }
    }

    public static BusinessCalendar defaults() {
        return new BusinessCalendar(Set.of(), Map.of(), BigDecimal.valueOf(200000), BigDecimal.ZERO);
    }

    public Day day(LocalDate date) {
        return days.getOrDefault(date, new Day(null, null, ""));
    }

    public boolean open(LocalDate date) {
        Boolean override = day(date).getOpen();
        return override != null ? override : !closed.contains(date.getDayOfWeek().getValue() % 7);
    }

    public BigDecimal forecast(LocalDate date) {
        if (!open(date)) return BigDecimal.ZERO;
        return day(date).getSales() == null ? baseSales : day(date).getSales();
    }
}
