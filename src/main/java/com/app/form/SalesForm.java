package com.app.form;

import java.math.BigDecimal;
import java.time.LocalDate;
/**
 * 通常売上、予備在庫率、特定日の売上見込みとメモを受け取ります。
 *
 * @author Toge23
 */
public final class SalesForm {
    /** 設定の対象日 */
    private LocalDate date;

    /** 通常の売上額（円） */
    private BigDecimal base;

    /** 予備在庫率（%） */
    private BigDecimal safety;

    /** 対象日の売上見込み額（円） */
    private BigDecimal sales;

    /** 対象日のメモ */
    private String note;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getBase() {
        return base;
    }

    public void setBase(BigDecimal base) {
        this.base = base;
    }

    public BigDecimal getSafety() {
        return safety;
    }

    public void setSafety(BigDecimal safety) {
        this.safety = safety;
    }

    public BigDecimal getSales() {
        return sales;
    }

    public void setSales(BigDecimal sales) {
        this.sales = sales;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
