package com.app.form;

import com.app.domain.Product;
import java.math.BigDecimal;
import static java.math.BigDecimal.*;

/**
 * 商品登録・編集フォームの入力内容を保持します。
 *
 * @author Toge23
 */
public final class ProductForm {
    /** 商品ID */
    private String id;

    /** 商品名 */
    private String name;

    /** 仕入れ先名 */
    private String vendor;

    /** 数量の単位 */
    private String unit;

    /** 単位当たりの価格（円） */
    private BigDecimal price;

    /** 現在庫 */
    private BigDecimal stock;

    /** 目標在庫 */
    private BigDecimal target;

    /** 発注単位 */
    private BigDecimal lot;

    /** 入荷予定数 */
    private BigDecimal incoming;

    /** 目標在庫を固定するかどうか */
    private boolean fixed;

    /** 商品カテゴリー */
    private String category;

    /** 商品ページの URL */
    private String url;

    /** 商品コード */
    private String code;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public BigDecimal getTarget() {
        return target;
    }

    public void setTarget(BigDecimal target) {
        this.target = target;
    }

    public BigDecimal getLot() {
        return lot;
    }

    public void setLot(BigDecimal lot) {
        this.lot = lot;
    }

    public BigDecimal getIncoming() {
        return incoming;
    }

    public void setIncoming(BigDecimal incoming) {
        this.incoming = incoming;
    }

    public boolean isFixed() {
        return fixed;
    }

    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public static ProductForm from(Product product) {
        ProductForm form = new ProductForm();
        form.id = product.getId();
        form.name = product.getName();
        form.vendor = product.getVendor();
        form.unit = product.getUnit();
        form.price = product.getPrice();
        form.stock = product.getStock();
        form.target = product.getTarget();
        form.lot = product.getLot();
        form.incoming = product.getIncoming();
        form.fixed = product.isFixed();
        form.category = product.getCategory();
        form.url = product.getUrl();
        form.code = product.getCode();
        return form;
    }

    public static ProductForm empty() {
        ProductForm form = new ProductForm();
        form.id = "";
        form.name = "";
        form.vendor = "";
        form.unit = "kg";
        form.price = ZERO;
        form.stock = ZERO;
        form.target = ZERO;
        form.lot = ONE;
        form.incoming = ZERO;
        form.category = "食材";
        form.url = "";
        form.code = "";
        return form;
    }
}
