package Util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dịch vụ lấy dữ liệu thời tiết thực tế từ OpenWeatherMap API.
 * 
 * Cấu hình cần thiết trong db.properties:
 *   weather.api.key=MÃ_API_CỦA_BẠN
 *   weather.city=Da Nang
 *   weather.country=VN
 */
public class WeatherService {

    private static final Logger LOGGER = Logger.getLogger(WeatherService.class.getName());
    private static final String BASE_URL =
        "https://api.openweathermap.org/data/2.5/weather?q=%s,%s&appid=%s&units=metric&lang=vi";

    /** Kết quả thời tiết đãơn giản (Dữ liệu nội bộ) */
    public static class WeatherResult {
        public final double   tempC;        // Nhiệt đãộ °C
        public final int      humidity;     // Độ ẩm %
        public final String   description; // Mô tả trạng thái (VD: "Tr\u1eddi quang", "M\u00e2y r\u1ea3i r\u00e1c")
        public final String   icon;        // Biểu tượng cảm xúc (Emoji) tương ứng
        public final String   city;        // Tên thành phố trả về từ API

        WeatherResult(double tempC, int humidity, String description, String icon, String city) {
            this.tempC = tempC; 
            this.humidity = humidity;
            this.description = description; 
            this.icon = icon; 
            this.city = city;
        }

        /** Chuỗi hiển thị đãẹp mắt cho UI Dashboard */
        public String toDisplayString() {
            return String.format("%.0f\u00c2\u00b0C   \u00f0\u0178\u2019\u00a7%d%%   %s %s", tempC, humidity, icon, description);
        }
    }

    private final String apiKey;
    private final String city;
    private final String country;

    public WeatherService() {
        Properties props = loadProps();
        this.apiKey  = props.getProperty("weather.api.key", "").trim();
        this.city    = props.getProperty("weather.city",    "Da Nang").trim();
        this.country = props.getProperty("weather.country", "VN").trim();
    }

    /** Tải cấu hình từ file db.properties trong resources */
    private Properties loadProps() {
        Properties p = new Properties();
        try (InputStream in = getClass().getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Kh\u00f4ng th\u1ec3 \u0111\u1ecdc db.properties cho WeatherService.", e);
        }
        return p;
    }

    /**
     * Gọi API OpenWeatherMap v\u00e0 trả về đãối tượng WeatherResult.
     * @return WeatherResult hoặc null nếu lỗi kết nối/API.
     */
    public WeatherResult fetchWeather() {
        if (apiKey.isEmpty()) {
            LOGGER.warning("weather.api.key ch\u01b0a \u0111\u01b0\u1ee3c thi\u1ebft l\u1eadp. H\u00e3y \u0111\u0103ng k\u00fd t\u1ea1i openweathermap.org");
            return null;
        }
        
        String urlStr = String.format(BASE_URL, encode(city), encode(country), apiKey);
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000); // 5 giây chờ kết nối
            conn.setReadTimeout(5000);    // 5 giây chờ nhận dữ liệu

            int code = conn.getResponseCode();
            if (code != 200) {
                LOGGER.warning("Weather API tr\u1ea3 v\u1ec1 m\u00e3 l\u1ed7i HTTP: " + code);
                return null;
            }

            String json = readResponse(conn);
            return parseJson(json);

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "L\u1ed7i k\u1ebft n\u1ed1i t\u1edbi Weather API (c\u00f3 th\u1ec3 do m\u1ea5t m\u1ea1ng).", e);
            return null;
        }
    }

    /** Đọc luồng dữ liệu từ kết nối HTTP */
    private String readResponse(HttpURLConnection conn) throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    /** Phân tích chuỗi JSON trả về (Sử dụng logic parse thủ công để tránh thêm thư viện ngoài) */
    private WeatherResult parseJson(String json) {
        try {
            double temp      = extractDouble(json, "\"temp\":");
            int humidity     = (int) extractDouble(json, "\"humidity\":");
            String desc      = extractString(json, "\"description\":\"");
            String mainCode  = extractString(json, "\"main\":\"");
            String cityName  = extractString(json, "\"name\":\"");

            if (desc != null && !desc.isEmpty()) {
                // Viết hoa chử cái đãầu tiên của mô tả
                desc = Character.toUpperCase(desc.charAt(0)) + desc.substring(1);
            }

            String emoji = toEmoji(mainCode);
            return new WeatherResult(temp, humidity, desc != null ? desc : "", emoji, cityName != null ? cityName : city);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "L\u1ed7i khi ph\u00e2n t\u00edch d\u1eef li\u1ec7u JSON th\u1eddi ti\u1ebft.", e);
            return null;
        }
    }

    /** Trích xuất giá trị số từ chuỗi JSON */
    private double extractDouble(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return 0;
        int start = idx + key.length();
        int end   = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.' || json.charAt(end) == '-'))
            end++;
        return Double.parseDouble(json.substring(start, end));
    }

    /** Trích xuất chuỗi text từ JSON */
    private String extractString(String json, String key) {
        int idx = json.indexOf(key);
        if (idx < 0) return null;
        int start = idx + key.length();
        int end   = json.indexOf("\"", start);
        return end > start ? json.substring(start, end) : null;
    }

    /** Chuyển mã trạng thái thời tiết sang Emoji tương ứng */
    private String toEmoji(String main) {
        if (main == null) return "\u00f0\u0178\u0152\u00a1\u00ef\u00b8\u008f";
        return switch (main.toLowerCase()) {
            case "clear"        -> "\u00e2\u02dc\u20ac\u00ef\u00b8\u008f"; // Trời quang
            case "clouds"       -> "\u00e2\u203a\u2026"; // Nhiều mây
            case "rain"         -> "\u00f0\u0178\u0152\u00a6\u00ef\u00b8\u008f"; // Có mưa
            case "drizzle"      -> "\u00f0\u0178\u0152\u00a6\u00ef\u00b8\u008f"; // Mưa phùn
            case "thunderstorm" -> "\u00e2\u203a\u02c6\u00ef\u00b8\u008f"; // Có dông
            case "snow"         -> "\u00e2\u009d\u201e\u00ef\u00b8\u008f"; // Có tuyết
            case "mist", "fog", "haze" -> "\u00f0\u0178\u0152\u00ab\u00ef\u00b8\u008f"; // Có sương mù
            default             -> "\u00f0\u0178\u0152\u00a1\u00ef\u00b8\u008f";
        };
    }

    /** Encode ký tự trắng thành dấu cộng cho URL */
    private String encode(String s) {
        return s.replace(" ", "+");
    }
}
