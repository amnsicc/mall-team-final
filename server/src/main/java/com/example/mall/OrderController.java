package com.example.mall;

import java.math.BigDecimal;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class OrderController {
    private static final String PENDING_PAYMENT = "待付款";
    private final JdbcTemplate jdbc;

    public OrderController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    record Item(Integer productId, Integer quantity) {}
    record Checkout(UUID requestId, List<Item> items) {}
    record Order(String id, String status, BigDecimal total) {}
    record Product(String name, BigDecimal price, int stock) {}
    record SavedOrder(String items, String status, BigDecimal total) {}

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Order create(@RequestHeader(value = "Authorization", required = false) String authorization,
                        @RequestBody Checkout checkout) {
        int userId = demoUserId(authorization);
        if (checkout.requestId() == null || checkout.items() == null || checkout.items().isEmpty()
                || checkout.items().size() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择要下单的商品");
        }

        // Lock products in ID order so concurrent checkouts use the same lock order.
        var items = new TreeMap<Integer, Integer>();
        for (Item item : checkout.items()) {
            if (item == null || item.productId() == null || item.productId() < 1
                    || item.quantity() == null || item.quantity() < 1
                    || items.putIfAbsent(item.productId(), item.quantity()) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "商品编号或数量无效");
            }
        }

        String id = checkout.requestId().toString();
        String fingerprint = items.toString();
        jdbc.update("""
            INSERT INTO orders (user_id, id, items_fingerprint, status) VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE id = id
            """, userId, id, fingerprint, PENDING_PAYMENT);
        SavedOrder saved = jdbc.queryForObject("""
            SELECT items_fingerprint, status, total FROM orders WHERE user_id = ? AND id = ? FOR UPDATE
            """, (rs, n) -> new SavedOrder(rs.getString(1), rs.getString(2), rs.getBigDecimal(3)), userId, id);
        if (!saved.items().equals(fingerprint)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "此提交编号已用于另一笔订单");
        }
        if (saved.total() != null) return new Order(id, saved.status(), saved.total());

        BigDecimal total = BigDecimal.ZERO;
        for (var item : items.entrySet()) {
            int productId = item.getKey();
            int quantity = item.getValue();
            Product product = jdbc.query("""
                SELECT name, price, stock FROM products WHERE id = ? FOR UPDATE
                """, (rs, n) -> new Product(rs.getString(1), rs.getBigDecimal(2), rs.getInt(3)), productId)
                .stream().findFirst().orElse(null);
            if (product == null || product.stock() < quantity) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "商品已下架或库存不足");
            }
            jdbc.update("UPDATE products SET stock = stock - ? WHERE id = ?", quantity, productId);
            jdbc.update("""
                INSERT INTO order_items (user_id, order_id, product_id, product_name, unit_price, quantity)
                VALUES (?, ?, ?, ?, ?, ?)
                """, userId, id, productId, product.name(), product.price(), quantity);
            total = total.add(product.price().multiply(BigDecimal.valueOf(quantity)));
        }
        jdbc.update("UPDATE orders SET total = ? WHERE user_id = ? AND id = ?", total, userId, id);
        return new Order(id, PENDING_PAYMENT, total);
    }

    // Match the course demo's existing mock session format.
    private int demoUserId(String authorization) {
        String prefix = "Bearer mock-token-";
        if (authorization != null && authorization.startsWith(prefix)) {
            try {
                int userId = Integer.parseInt(authorization.substring(prefix.length()));
                if (userId > 0) return userId;
            } catch (NumberFormatException ignored) {
                // Invalid demo credentials are handled below.
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录");
    }
}
