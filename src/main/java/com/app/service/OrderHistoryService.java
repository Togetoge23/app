package com.app.service;

import com.app.domain.Order;
import com.app.form.ReceiptForm;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.RequestScope;

import static com.app.service.ServiceValidation.*;

/**
 * 発注履歴を取得し、納品に応じて発注明細と在庫を更新します。
 *
 * @author Toge23
 */
@Service
@RequestScope
public class OrderHistoryService {
    private final SmartOrderSession session;
    private final ProductService products;

    public OrderHistoryService(SmartOrderSession session, ProductService products) {
        this.session = session;
        this.products = products;
    }

    public List<Order> history() {
        return List.copyOf(session.history);
    }

    public void receive(ReceiptForm f) {
        Order order = session.history.stream().filter(o -> o.getDate().equals(f.getOrder())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("履歴が見つかりません。"));
        require(f.getLine() >= 0 && f.getLine() < order.getItems().size(), "明細が見つかりません。");
        var lines = new ArrayList<>(order.getItems());
        var line = lines.get(f.getLine());
        var p = products.product(line.getId());
        var qty = positive(f.getQuantity());
        require(qty.compareTo(p.getIncoming()) <= 0 && qty.add(line.getReceived()).compareTo(line.getQuantity()) <= 0,
                "入荷予定または未納品の数量を超えています。");
        lines.set(f.getLine(), new Order.Line(line.getId(), line.getName(), line.getUnit(), line.getQuantity(), line.getReceived().add(qty)));
        session.products.put(p.getId(), p.inventory(p.getStock().add(qty), p.getIncoming().subtract(qty)));
        session.history.set(session.history.indexOf(order), new Order(order.getDate(), order.getDelivery(), order.getTotal(), List.copyOf(lines)));
    }
}
