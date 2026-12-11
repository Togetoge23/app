package com.app.service;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Locale;
import java.util.Set;

/**
 * 業務サービスで共通して使う必須項目、数量、URL の検証を提供します。
 *
 * @author Toge23
 */
final class ServiceValidation {
    private ServiceValidation() {}

    static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    static String required(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("必須項目を入力してください。");
        }
        return text.strip();
    }

    static BigDecimal number(BigDecimal n) {
        if (n == null || n.signum() < 0 || n.precision() > 40 || Math.abs((long) n.scale()) > 24) {
            throw new IllegalArgumentException("数量・金額には有効な正の数または0を入力してください。");
        }
        return n;
    }

    static BigDecimal positive(BigDecimal n) {
        require(number(n).signum() > 0, "0より大きい数を入力してください。");
        return n;
    }

    static String website(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String url = raw.strip();
        if (!url.contains(":")) url = "https://" + url;
        URI uri = URI.create(url);
        require(uri.getHost() != null && Set.of("https","http").contains(uri.getScheme().toLowerCase(Locale.ROOT)),
                "商品・仕入れ先のURLを確認してください。");
        return uri.toASCIIString();
    }
}
