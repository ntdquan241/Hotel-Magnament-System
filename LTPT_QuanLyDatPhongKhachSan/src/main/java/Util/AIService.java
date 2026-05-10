package Util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * AIService - Dịch vụ kết nối với Google Gemini AI API.
 * Hỗ trợ hội thoại đơn và hội thoại nhiều lượt (multi-turn conversation).
 */
public class AIService {
    private static final Logger LOGGER = Logger.getLogger(AIService.class.getName());
    private static final String API_ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=%s";

    private final String apiKey;
    private final ObjectMapper mapper;

    public AIService() {
        this.mapper = new ObjectMapper();
        Properties props = new Properties();
        try (var in = getClass().getResourceAsStream("/db.properties")) {
            if (in != null) props.load(in);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Không thể đọc db.properties", e);
        }
        this.apiKey = props.getProperty("ai.api.key", "").trim();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  PUBLIC API
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Gửi câu hỏi đơn tới AI kèm dữ liệu ngữ cảnh.
     */
    public String askAI(String prompt, String context) throws Exception {
        return askAIWithHistory(prompt, context, null);
    }

    /**
     * Gửi câu hỏi tới AI kèm lịch sử hội thoại nhiều lượt.
     * @param prompt       Câu hỏi mới nhất
     * @param context      Dữ liệu thời gian thực (doanh thu, phòng, thời tiết...)
     * @param history      Lịch sử hội thoại: mỗi phần tử là String[]{"USER"/"AI", "nội dung", "time"}
     */
    public String askAIWithHistory(String prompt, String context, List<String[]> history) throws Exception {
        if (apiKey.isEmpty() || apiKey.equals("YOUR_GEMINI_API_KEY_HERE")) {
            return generateMockResponse(prompt, context);
        }

        URL url = new URL(String.format(API_ENDPOINT, apiKey));
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        // System instruction (persona)
        String systemInstruction =
            "Bạn là Trợ lý AI thông minh của Khách sạn Gia Minh. " +
            "Dưới đây là dữ liệu thời gian thực của hệ thống: " + context + "\n" +
            "Hãy trả lời ngắn gọn, chuyên nghiệp và thân thiện bằng tiếng Việt. " +
            "Dùng emoji phù hợp để trả lời sinh động hơn. " +
            "Nếu câu hỏi không liên quan đến khách sạn, hãy lịch sự từ chối và gợi ý hỏi về nghiệp vụ khách sạn.";

        // Tạo cấu trúc JSON cho Gemini (multi-turn)
        ObjectNode root = mapper.createObjectNode();

        // System instruction
        ObjectNode sysNode = root.putObject("systemInstruction");
        sysNode.putArray("parts").addObject().put("text", systemInstruction);

        // Contents: lịch sử hội thoại + câu hỏi mới
        ArrayNode contents = root.putArray("contents");

        if (history != null) {
            for (String[] msg : history) {
                String role = "USER".equals(msg[0]) ? "user" : "model";
                // Bỏ qua tin nhắn chào của AI (role = model đầu tiên)
                if ("model".equals(role) && history.indexOf(msg) == 0) continue;
                ObjectNode turn = contents.addObject();
                turn.put("role", role);
                turn.putArray("parts").addObject().put("text", msg[1]);
            }
        }

        // Câu hỏi hiện tại
        ObjectNode current = contents.addObject();
        current.put("role", "user");
        current.putArray("parts").addObject().put("text", prompt);

        // Cấu hình generation
        ObjectNode genConfig = root.putObject("generationConfig");
        genConfig.put("temperature", 0.7);
        genConfig.put("maxOutputTokens", 500);
        genConfig.put("topP", 0.9);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(mapper.writeValueAsBytes(root));
        }

        int code = conn.getResponseCode();
        if (code != 200) {
            // Đọc error body để debug
            try (BufferedReader err = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line; while ((line = err.readLine()) != null) sb.append(line);
                LOGGER.warning("AI API Error " + code + ": " + sb);
            }
            return "⚠️ Tôi đang bận một chút, hãy thử lại sau nhé! (Lỗi HTTP " + code + ")";
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            JsonNode resp = mapper.readTree(br);
            JsonNode candidates = resp.path("candidates");
            if (candidates.isEmpty()) return "⚠️ AI không trả về kết quả. Hãy thử lại!";
            return candidates.get(0)
                .path("content").path("parts").get(0)
                .path("text").asText().trim();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MOCK RESPONSE (khi chưa có API Key)
    // ─────────────────────────────────────────────────────────────────────────

    private String generateMockResponse(String prompt, String context) {
        String p = prompt.toLowerCase();

        if (p.contains("doanh thu") || p.contains("tiền") || p.contains("dự báo")) {
            String revenue = extractFromContext(context, "Doanh thu hôm nay");
            String forecast = extractFromContext(context, "Dự báo doanh thu");
            return "📊 Báo cáo tài chính:\n\n"
                + "💰 " + revenue + "\n"
                + "📈 " + forecast + "\n\n"
                + "💡 Tip: Cấu hình Gemini API Key thật để nhận phân tích sâu hơn!";

        } else if (p.contains("phòng") || p.contains("trống") || p.contains("tình trạng")) {
            String rooms = extractFromContext(context, "Trạng thái phòng");
            return "🏨 Báo cáo phòng hiện tại:\n\n" + rooms + "\n\n"
                + "💡 Vào trang Sơ đồ phòng để xem chi tiết từng phòng!";

        } else if (p.contains("thời tiết") || p.contains("nắng") || p.contains("mưa") || p.contains("nhiệt độ")) {
            String weather = extractFromContext(context, "Thời tiết");
            return "🌤️ Thông tin thời tiết:\n\n" + weather + "\n\n"
                + "💡 Cấu hình weather.api.key trong db.properties để có dữ liệu thật!";

        } else if (p.contains("khuyến mãi") || p.contains("giảm giá") || p.contains("ưu đãi")) {
            String km = extractFromContext(context, "Khuyến mãi");
            return "🎁 Chương trình ưu đãi hiện có:\n\n" + km + "\n\n"
                + "💡 Vào trang Khuyến mãi để xem đầy đủ chi tiết!";

        } else if (p.contains("xin chào") || p.contains("chào") || p.contains("hello") || p.contains("hi")) {
            return "👋 Xin chào! Tôi là Trợ lý AI Gia Minh (chế độ mô phỏng).\n\n"
                + "Tôi có thể trả lời các câu hỏi về:\n"
                + "• 📊 Doanh thu & dự báo\n"
                + "• 🏨 Tình trạng phòng\n"
                + "• 🌤️ Thời tiết\n"
                + "• 🎁 Khuyến mãi\n\n"
                + "Hãy nhấn vào các nút gợi ý bên dưới hoặc gõ câu hỏi nhé!";

        } else if (p.contains("giúp") || p.contains("help") || p.contains("hỗ trợ")) {
            return "🤝 Tôi có thể hỗ trợ bạn:\n\n"
                + "• 📊 \"Doanh thu hôm nay là bao nhiêu?\"\n"
                + "• 🏨 \"Còn bao nhiêu phòng trống?\"\n"
                + "• 🌤️ \"Thời tiết hôm nay thế nào?\"\n"
                + "• 🎁 \"Có khuyến mãi gì không?\"\n"
                + "• 📈 \"Dự báo doanh thu tháng tới?\"\n\n"
                + "⚡ Cấu hình Gemini API Key để tôi có thể trả lời mọi câu hỏi!";

        } else {
            return "🤔 Tôi chưa hiểu ý bạn. Hãy hỏi tôi về:\n"
                + "• Doanh thu, tài chính\n"
                + "• Tình trạng phòng\n"
                + "• Thời tiết\n"
                + "• Khuyến mãi\n\n"
                + "Hoặc nhấn các nút gợi ý bên dưới!\n\n"
                + "💡 Thêm Gemini API Key vào db.properties để tôi hiểu mọi câu hỏi.";
        }
    }

    private String extractFromContext(String context, String keyword) {
        if (context == null || context.isEmpty()) return "Không có dữ liệu.";
        String[] parts = context.split("\\. ");
        for (String s : parts) {
            if (s.contains(keyword)) return s.trim() + ".";
        }
        return "Không tìm thấy dữ liệu về " + keyword + ".";
    }
}
