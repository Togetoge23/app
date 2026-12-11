package com.app.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
/**
 * 仕入れ先の連絡先と発注方法を保持します。
 *
 * @author Toge23
 */
public final class Supplier {
    /** 仕入れ先名 */
    private final String name;

    /** 発注方法 */
    private final String method;

    /** 発注サイトの URL */
    private final String url;

    /** 発注先メールアドレス */
    private final String email;

    /** 電話または FAX 番号 */
    private final String phone;

    /** 発注締切時刻 */
    private final String cutoff;

    @JsonCreator
    public Supplier(
            @JsonProperty("name") String name,
            @JsonProperty("method") String method,
            @JsonProperty("url") String url,
            @JsonProperty("email") String email,
            @JsonProperty("phone") String phone,
            @JsonProperty("cutoff") String cutoff) {
        this.name = name;
        this.method = method;
        this.url = url;
        this.email = email;
        this.phone = phone;
        this.cutoff = cutoff;
    }

    public String getName() {
        return name;
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getCutoff() {
        return cutoff;
    }
}
