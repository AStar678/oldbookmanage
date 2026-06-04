package com.book.secondhand.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Slf4j
@Service
public class AiAgentService {

    private static final String DEEPSEEK_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = "sk-13d88a1b8f79455194813f40e7972fea";
    private static final String MODEL = "deepseek-chat";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public AiAgentService(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    private static final String DB_SCHEMA = """
            你是一个MySQL数据库查询助手。根据用户的自然语言问题，生成一条SELECT SQL查询。
            只返回JSON格式，不要有任何其他文字或代码块标记。JSON格式为：{"sql":"SELECT ...", "summary":"一句话说明查询结果"}
            
            数据库表结构：
            
            inventory (库存表，每本书一条记录)
              id BIGINT, code VARCHAR(50) 识别码, book_info_id BIGINT, agent_id BIGINT,
              quality TINYINT 品质:1-优/2-良/3-一般, status TINYINT 状态:0-在库/1-已上架/2-已售出/3-已退货,
              cost DECIMAL(10,2) 成本/收购价, sale_price DECIMAL(10,2) 实际销售价,
              warehouse_code VARCHAR(20), shelf_code VARCHAR(20), location VARCHAR(100),
              inbound_time DATETIME 入库时间, create_time DATETIME
            
            sales_order (销售订单表)
              id BIGINT, order_no VARCHAR(50) 订单编号, buyer_name VARCHAR(100), buyer_phone VARCHAR(20),
              buyer_address VARCHAR(255), transaction_code VARCHAR(50),
              total_amount DECIMAL(10,2) 订单金额, status TINYINT 状态:0-待付款/1-已付款/2-已批准/3-已发货/4-已完成/5-已取消,
              pay_time DATETIME 付款时间, ship_time DATETIME 发货时间, complete_time DATETIME,
              create_time DATETIME 创建时间
            
            sales_order_item (订单明细表)
              id BIGINT, order_id BIGINT, inventory_id BIGINT,
              book_title VARCHAR(200), quality TINYINT, code VARCHAR(50),
              sale_price DECIMAL(10,2), quantity INT, amount DECIMAL(10,2)
            
            book_info (书籍信息表)
              id BIGINT, isbn VARCHAR(20), title VARCHAR(200), author VARCHAR(100),
              publisher VARCHAR(100), category VARCHAR(50),
              purchase_price DECIMAL(10,2), sale_price DECIMAL(10,2)
            
            recycle_request (回收申请表)
              id BIGINT, seller_name VARCHAR(50), seller_phone VARCHAR(20),
              book_title VARCHAR(200), isbn VARCHAR(20), author VARCHAR(100),
              publisher VARCHAR(100), category VARCHAR(50),
              status TINYINT 状态:0-待审核/1-已通过/2-已驳回/3-已确认/4-已付款/5-已入库,
              offer_price DECIMAL(10,2) 报价, create_time DATETIME, payment_time DATETIME
            
            exchange_record (换货记录表)
              id BIGINT, order_id BIGINT, old_inventory_id BIGINT, new_inventory_id BIGINT,
              reason VARCHAR(255), status TINYINT 状态:0-待审核/1-已完成/2-已驳回/3-待仓库处理,
              create_time DATETIME
            
            warehouse_shelf (仓库货架表)
              id BIGINT, warehouse_code VARCHAR(20), warehouse_name VARCHAR(50),
              shelf_code VARCHAR(20), shelf_name VARCHAR(50)
            
            agent (代理表)
              id BIGINT, name VARCHAR(100), contact VARCHAR(50), phone VARCHAR(20), address VARCHAR(255)
            
            sys_user (系统用户表)
              id BIGINT, username VARCHAR(50), real_name VARCHAR(50), phone VARCHAR(20),
              role VARCHAR(20) 角色:admin/manager/staff, status TINYINT
            
            重要规则：
            1. 只生成SELECT查询，不要任何其他SQL操作
            2. 金额字段使用ROUND保留2位小数
            3. 时间范围查询用>=和<确保准确性
            4. 优先使用LIKE进行模糊匹配
            5. 查询结果限制最多200条
            """;

    public Map<String, Object> query(String question) {
        try {
            // 1. 调用 DeepSeek 生成 SQL
            String content = callDeepSeek(DB_SCHEMA, question);
            log.info("DeepSeek raw response: {}", content);
            
            // 2. 清理响应并解析 JSON
            content = cleanJson(content);
            JsonNode json = objectMapper.readTree(content);
            String sql = json.get("sql").asText();
            String summary = json.get("summary").asText();

            // 3. 安全检查
            String upper = sql.trim().toUpperCase();
            if (!upper.startsWith("SELECT")) {
                throw new RuntimeException("只允许查询操作，生成的SQL: " + sql);
            }
            for (String kw : List.of("DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "TRUNCATE", "CREATE", "EXEC", "EXECUTE")) {
                if (upper.matches(".*\\b" + kw + "\\b.*")) {
                    throw new RuntimeException("不允许执行 " + kw + " 操作");
                }
            }

            // 4. 执行 SQL
            log.info("Executing SQL: {}", sql);
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);

            // 5. 提取列名
            List<String> columns = rows.isEmpty() ? List.of() :
                    new ArrayList<>(rows.get(0).keySet());

            // 6. 转换值
            List<Map<String, Object>> cleanRows = rows.stream().map(row -> {
                Map<String, Object> clean = new LinkedHashMap<>();
                row.forEach((k, v) -> clean.put(k, v != null ? v.toString() : ""));
                return clean;
            }).toList();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("summary", summary);
            result.put("columns", columns);
            result.put("rows", cleanRows);
            result.put("totalRows", rows.size());
            return result;

        } catch (Exception e) {
            log.error("AI agent query failed", e);
            throw new RuntimeException("查询失败: " + e.getMessage());
        }
    }

    private String cleanJson(String content) {
        content = content.trim();
        // 移除 markdown 代码块
        if (content.startsWith("```")) {
            content = content.replaceAll("```[a-z]*\\s*", "").replaceAll("```\\s*", "").trim();
        }
        // 尝试找到第一个 { 和最后一个 }
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        if (start >= 0 && end > start) {
            content = content.substring(start, end + 1);
        }
        return content;
    }

    private String callDeepSeek(String systemPrompt, String userQuestion) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", MODEL);
        body.put("temperature", 0);
        body.put("max_tokens", 2000);
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userQuestion)
        ));

        String jsonBody = objectMapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY)
                .timeout(Duration.ofSeconds(60))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("DeepSeek API error: " + response.statusCode() + " " + response.body());
        }

        JsonNode root = objectMapper.readTree(response.body());
        return root.path("choices").get(0).path("message").path("content").asText();
    }
}
