package com.app.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * 在庫管理と発注に使う商品の設定および在庫数を保持します。
 *
 * @author Toge23
 */
public final class Product {
    /** 商品 ID */
    private final String id;

    /** 商品名 */
    private final String name;

    /** 仕入れ先名 */
    private final String vendor;

    /** 数量の単位 */
    private final String unit;

    /** 単位当たりの価格（円） */
    private final BigDecimal price;

    /** 現在庫 */
    private final BigDecimal stock;

    /** 目標在庫 */
    private final BigDecimal target;

    /** 発注単位 */
    private final BigDecimal lot;

    /** 入荷予定数 */
    private final BigDecimal incoming;

    /** 目標在庫を売上見込みに連動させず固定するかどうか */
    private final boolean fixed;

    /** 商品カテゴリー */
    private final String category;

    /** 商品ページの URL */
    private final String url;

    /** 仕入れ先の商品コード */
    private final String code;

    @JsonCreator
    public Product(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("vendor") String vendor,
            @JsonProperty("unit") String unit,
            @JsonProperty("price") BigDecimal price,
            @JsonProperty("stock") BigDecimal stock,
            @JsonProperty("target") BigDecimal target,
            @JsonProperty("lot") BigDecimal lot,
            @JsonProperty("incoming") BigDecimal incoming,
            @JsonProperty("fixed") Boolean fixed,
            @JsonProperty("category") String category,
            @JsonProperty("url") String url,
            @JsonProperty("code") String code) {
        this.id = id;
        this.name = name;
        this.vendor = vendor;
        this.unit = unit;
        this.price = price;
        this.stock = stock;
        this.target = target;
        this.lot = lot;
        this.incoming = incoming;
        this.fixed = Boolean.TRUE.equals(fixed);
        this.category = category;
        this.url = url;
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVendor() {
        return vendor;
    }

    public String getUnit() {
        return unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public BigDecimal getTarget() {
        return target;
    }

    public BigDecimal getLot() {
        return lot;
    }

    public BigDecimal getIncoming() {
        return incoming;
    }

    public boolean isFixed() {
        return fixed;
    }

    public String getCategory() {
        return category;
    }

    public String getUrl() {
        return url;
    }

    public String getCode() {
        return code;
    }

    public Product inventory(BigDecimal stock, BigDecimal incoming) {
        return new Product(id, name, vendor, unit, price, stock, target, lot, incoming, fixed, category, url, code);
    }
}
