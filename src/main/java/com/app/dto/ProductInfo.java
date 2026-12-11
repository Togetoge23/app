package com.app.dto;

import java.math.BigDecimal;

/**
 * 商品ページから判別・抽出した情報を商品登録画面に返します。
 *
 * @author Toge23
 */
public final class ProductInfo {
    /** 正規化された商品ページの URL */
    private final String url;

    /** 判別した仕入れ先名 */
    private final String vendor;

    /** 抽出した商品名 */
    private final String name;

    /** 抽出した商品コード */
    private final String code;

    /** ページに掲載された円建て価格。取得できない場合は null です。 */
    private final BigDecimal listedPrice;

    public ProductInfo(
            String url,
            String vendor,
            String name,
            String code,
            BigDecimal listedPrice) {
        this.url = url;
        this.vendor = vendor;
        this.name = name;
        this.code = code;
        this.listedPrice = listedPrice;
    }

    public String getUrl() {
        return url;
    }

    public String getVendor() {
        return vendor;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getListedPrice() {
        return listedPrice;
    }
}
