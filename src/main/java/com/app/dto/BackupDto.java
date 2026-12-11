package com.app.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.app.domain.*;
import java.util.List;

/**
 * 商品の一覧、発注履歴、仕入れ先、営業設定を JSON バックアップとやり取りします。
 *
 * @author Toge23
 */
public final class BackupDto {
    /** 商品一覧 */
    private final List<Product> items;

    /** 発注履歴 */
    private final List<Order> history;

    /** 登録済みの仕入れ先一覧 */
    private final List<Supplier> vendors;

    /** 営業カレンダーと売上設定 */
    private final BusinessCalendar calendar;

    @JsonCreator
    public BackupDto(
            @JsonProperty("items") List<Product> items,
            @JsonProperty("history") List<Order> history,
            @JsonProperty("vendors") List<Supplier> vendors,
            @JsonProperty("calendar") BusinessCalendar calendar) {
        this.items = items;
        this.history = history;
        this.vendors = vendors;
        this.calendar = calendar;
    }

    public List<Product> getItems() {
        return items;
    }

    public List<Order> getHistory() {
        return history;
    }

    public List<Supplier> getVendors() {
        return vendors;
    }

    public BusinessCalendar getCalendar() {
        return calendar;
    }
}
