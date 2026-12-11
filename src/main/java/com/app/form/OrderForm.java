package com.app.form;

import java.time.LocalDate;
/**
 * 発注確定フォームから仕入れ先と納品予定日を受け取ります。
 *
 * @author Toge23
 */
public final class OrderForm {
    /** 発注先の名前 */
    private String vendor;

    /** 納品予定日 */
    private LocalDate delivery;

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public LocalDate getDelivery() {
        return delivery;
    }

    public void setDelivery(LocalDate delivery) {
        this.delivery = delivery;
    }
}
