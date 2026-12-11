package com.app.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * 確定した発注の日時、納品予定日、合計金額、明細を保持します。
 *
 * @author Toge23
 */
public final class Order {
    /** 発注を確定した日時 */
    private final Instant date;

    /** 納品予定日 */
    private final LocalDate delivery;

    /** 発注の合計金額（円） */
    private final BigDecimal total;

    /** 発注明細 */
    private final List<Line> items;

    @JsonCreator
    public Order(
            @JsonProperty("date") Instant date,
            @JsonProperty("delivery") LocalDate delivery,
            @JsonProperty("total") BigDecimal total,
            @JsonProperty("items") List<Line> items) {
        this.date = date;
        this.delivery = delivery;
        this.total = total;
        this.items = items;
    }

    public Instant getDate() {
        return date;
    }

    public LocalDate getDelivery() {
        return delivery;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<Line> getItems() {
        return items;
    }

    /**
     * 発注明細ごとの発注数量と納品済み数量を保持します。
     *
     * @author Toge23
     */
    public static final class Line {
        /** 商品 ID */
        private final String id;

        /** 発注時の商品名 */
        private final String name;

        /** 数量の単位 */
        private final String unit;

        /** 発注数量 */
        private final BigDecimal quantity;

        /** 納品済みの累計数量 */
        private final BigDecimal received;

        @JsonCreator
        public Line(
                @JsonProperty("id") String id,
                @JsonProperty("name") String name,
                @JsonProperty("unit") String unit,
                @JsonProperty("quantity") BigDecimal quantity,
                @JsonProperty("received") BigDecimal received) {
            this.id = id;
            this.name = name;
            this.unit = unit;
            this.quantity = quantity;
            this.received = received == null ? BigDecimal.ZERO : received;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getUnit() {
            return unit;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public BigDecimal getReceived() {
            return received;
        }
    }
}
