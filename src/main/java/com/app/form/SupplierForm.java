package com.app.form;

/**
 * 仕入れ先の登録・編集フォームの入力内容を保持します。
 *
 * @author Toge23
 */
public final class SupplierForm {
    /** 仕入れ先名 */
    private String name;

    /** 発注方法 */
    private String method;

    /** 発注サイトの URL */
    private String url;

    /** 発注先メールアドレス */
    private String email;

    /** 電話または FAX 番号 */
    private String phone;

    /** 発注締切時刻 */
    private String cutoff;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCutoff() {
        return cutoff;
    }

    public void setCutoff(String cutoff) {
        this.cutoff = cutoff;
    }
}
