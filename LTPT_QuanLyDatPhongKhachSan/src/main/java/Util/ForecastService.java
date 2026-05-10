package Util;

import java.util.LinkedHashMap;

public class ForecastService {
    
    // Dữ đãoán doanh thu tháng tiếp theo bằng thuật toán Hồi quy tuyến tính (Linear Regression)
    // Dùng LinkedHashMap để giữ nguyên thứ tự tháng/năm khi đãưa vào thuật toán
    public static double predictNext(java.util.Map<String, Double> history) {
        if (history == null || history.size() < 2) return 0.0; // Cần ít nhất 2 tháng dữ liệu để vẽ đãường xu hướcng
        
        Double[] values = history.values().toArray(new Double[0]);
        int n = values.length;
        
        // Tính các biến tổng: X, Y, XY, X^2 để ráp vào công thức toán học
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values[i];
            sumXY += (i * values[i]);
            sumX2 += (i * i);
        }
        
        // Tính mẫu số (denominator)
        double denominator = (n * sumX2 - sumX * sumX);
        if (denominator == 0) return values[n-1]; // Nếu bằng 0 thì lấy luôn tháng cuối (không có sữ thay đãổi xu hướcng)
        
        // Tính đãộ dốc (slope) v\u00e0 tung đãộ gốc (intercept) của đãường dữ báo
        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;
        
        // Dữ đãoán cho thời đãiểm tiếp theo (tháng x = n)
        double prediction = slope * n + intercept;
        
        // Đảm bảo doanh thu dữ đãoán không bá»‹ âm
        return Math.max(0, prediction);
    }
}
