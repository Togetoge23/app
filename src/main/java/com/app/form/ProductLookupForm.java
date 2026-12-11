package com.app.form;

import java.util.List;

/**
 * 商品情報の検索に使う URL とページから取得した構造化データを受け取ります。
 *
 * @author Toge23
 */
public final class ProductLookupForm {
    /** 商品ページの URL */
    private String url;

    /** ページ内の JSON-LD データ */
    private List<String> scripts;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<String> getScripts() {
        return scripts;
    }

    public void setScripts(List<String> scripts) {
        this.scripts = scripts;
    }
}
