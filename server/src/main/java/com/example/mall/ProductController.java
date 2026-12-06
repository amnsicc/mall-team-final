package com.example.mall;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProductController {
    private final JdbcTemplate jdbc;

    public ProductController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping("/_meta")
    public Map<String, Object> meta() {
        return Map.of("engine", "MySQL " + jdbc.queryForObject("SELECT VERSION()", String.class),
            "database", jdbc.queryForObject("SELECT DATABASE()", String.class), "table", "products",
            "products", jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class),
            "note", "商品来自 MySQL products 表，由 JdbcTemplate 执行 SQL 查询。");
    }

    private record Filter(String sql, List<Object> args) {}

    private Filter filter(Map<String, String> params) {
        String sql = " FROM products WHERE 1=1";
        List<Object> args = new ArrayList<>();
        String keyword = params.getOrDefault("q", "").trim();
        // Preserve the existing Week 10 API's escaped literal name_like searches.
        if (keyword.isEmpty() && params.containsKey("name_like")) {
            keyword = params.get("name_like").replaceAll("\\\\(.)", "$1");
        }
        if (!keyword.isEmpty()) {
            sql += " AND LOCATE(LOWER(?), LOWER(name)) > 0";
            args.add(keyword);
        }
        String category = params.get("category");
        if (category != null && !category.isBlank() && !category.equals("all")) {
            sql += " AND category=?";
            args.add(category);
        }
        return new Filter(sql, args);
    }

    private int positiveInt(String value, int fallback, int max) {
        try {
            int number = value == null ? fallback : Integer.parseInt(value);
            if (number < 1 || number > max) throw new NumberFormatException();
            return number;
        } catch (NumberFormatException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "分页参数必须为范围内正整数");
        }
    }

    @GetMapping("/products")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam Map<String, String> params) {
        Filter filter = filter(params);
        Long total = jdbc.queryForObject("SELECT COUNT(*)" + filter.sql(), Long.class, filter.args().toArray());
        String order = "desc".equals(params.get("_order")) ? " DESC" : " ASC";
        String sql = "SELECT *" + filter.sql() + " ORDER BY id" + order;
        List<Object> args = new ArrayList<>(filter.args());
        if (params.containsKey("_limit")) {
            int limit = positiveInt(params.get("_limit"), 5, 1000);
            int page = positiveInt(params.get("_page"), 1, 1000000);
            sql += " LIMIT ? OFFSET ?";
            args.add(limit);
            args.add((page - 1) * limit);
        }
        return ResponseEntity.ok().header("X-Total-Count", String.valueOf(total))
            .body(jdbc.queryForList(sql, args.toArray()));
    }

    @GetMapping("/products/count")
    public Map<String, Long> count(@RequestParam Map<String, String> params) {
        Filter filter = filter(params);
        return Map.of("total", jdbc.queryForObject("SELECT COUNT(*)" + filter.sql(), Long.class, filter.args().toArray()));
    }

    @GetMapping("/products/{id}")
    public Map<String, Object> one(@PathVariable long id) {
        var rows = jdbc.queryForList("SELECT * FROM products WHERE id=?", id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在");
        return rows.getFirst();
    }

    private Map<String, Object> payload(Map<String, Object> body) {
        try {
            String name = String.valueOf(body.getOrDefault("name", "")).trim();
            BigDecimal price = new BigDecimal(String.valueOf(body.get("price")));
            int stock = new BigDecimal(String.valueOf(body.get("stock"))).intValueExact();
            String category = String.valueOf(body.get("category"));
            String img = String.valueOf(body.get("img"));
            if (name.length() < 2 || name.length() > 30 || price.signum() <= 0 || price.scale() > 2
                || stock < 0 || !Set.of("keyboard", "mouse", "hub").contains(category)
                || !Pattern.matches("/img/[A-Za-z0-9_.-]+", img)) {
                throw new IllegalArgumentException();
            }
            return Map.of("name", name, "price", price, "stock", stock, "category", category, "img", img);
        } catch (RuntimeException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请检查商品名称、价格、库存、分类和图片字段");
        }
    }

    @PostMapping("/products")
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        Number id = new SimpleJdbcInsert(jdbc).withTableName("products")
            .usingColumns("name", "price", "stock", "category", "img")
            .withoutTableColumnMetaDataAccess().usingGeneratedKeyColumns("id")
            .executeAndReturnKey(payload(body));
        return ResponseEntity.status(201).body(one(id.longValue()));
    }

    @PutMapping("/products/{id}")
    public Map<String, Object> update(@PathVariable long id, @RequestBody Map<String, Object> body) {
        one(id);
        var data = payload(body);
        jdbc.update("UPDATE products SET name=?,price=?,stock=?,category=?,img=? WHERE id=?",
            data.get("name"), data.get("price"), data.get("stock"), data.get("category"), data.get("img"), id);
        return one(id);
    }

    @PatchMapping("/products/{id}")
    public Map<String, Object> patch(@PathVariable long id, @RequestBody Map<String, Object> body) {
        var next = new LinkedHashMap<>(one(id));
        next.putAll(body);
        return update(id, next);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> remove(@PathVariable long id) {
        if (jdbc.update("DELETE FROM products WHERE id=?", id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在");
        }
        return ResponseEntity.noContent().build();
    }
}
