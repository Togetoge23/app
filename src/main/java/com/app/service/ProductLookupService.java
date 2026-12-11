package com.app.service;

import com.app.domain.Supplier;
import com.app.dto.ProductInfo;
import com.app.form.ProductLookupForm;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.util.*;

/**
 * 商品ページの URL から仕入れ先を判別し、JSON-LD から商品情報を抽出します。
 *
 * @author Toge23
 */
@Service
public class ProductLookupService {
    private final ObjectMapper mapper;

    public ProductLookupService(ObjectMapper mapper) { this.mapper = mapper; }

    public ProductInfo lookup(ProductLookupForm form, Collection<Supplier> suppliers) {
        String url = ServiceValidation.website(form.getUrl());
        if (url.isBlank()) throw new IllegalArgumentException("商品ページURLを入力してください。");
        String host = URI.create(url).getHost().toLowerCase(Locale.ROOT);
        String vendor = "";
        if (host.equals("tanomail.com") || host.endsWith(".tanomail.com")) vendor = "たのめーる";
        else if (host.equals("kakuyasu.co.jp") || host.endsWith(".kakuyasu.co.jp")) vendor = "カクヤス";
        else for (Supplier s : suppliers) {
            if (s.getUrl() != null && host.equalsIgnoreCase(URI.create(s.getUrl()).getHost())) {
                vendor = s.getName();
                break;
            }
        }
        if (form.getScripts() != null) for (String script : form.getScripts()) {
            try {
                JsonNode product = findProduct(mapper.readTree(script));
                if (product == null) continue;
                var offer = product.path("offers");
                if (offer.isArray()) offer = offer.path(0);
                BigDecimal price = null;
                if ("JPY".equals(offer.path("priceCurrency").asString(""))) {
                    try {
                        var amount = new BigDecimal(offer.path("price").asString(""));
                        if (amount.signum() >= 0 && amount.precision() <= 20 && Math.abs((long)amount.scale()) <= 12) price = amount;
                    } catch (NumberFormatException ignored) { }
                }
                return new ProductInfo(url, vendor, product.path("name").asString(""), product.path("sku").asString(""), price);
            } catch (JacksonException ignored) { }
        }
        return new ProductInfo(url, vendor, "", "", null);
    }

    private JsonNode findProduct(JsonNode node) {
        if (node == null) return null;
        if (node.isArray()) {
            for (JsonNode child : node) {
                var found = findProduct(child);
                if (found != null) return found;
            }
        } else if (node.isObject()) {
            var type = node.path("@type");
            if ("Product".equals(type.asString(""))) return node;
            if (type.isArray()) for (var t : type) if ("Product".equals(t.asString(""))) return node;
            return findProduct(node.get("@graph"));
        }
        return null;
    }
}
