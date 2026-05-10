package Util;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class FinancialCalculator {

    // Tính tổng tiền phòng, có tính cả phụ thu nếu khách check-out trễ
    public static BigDecimal calculateRoomTotal(BigDecimal basePrice, LocalDateTime checkIn, LocalDateTime actualCheckOut, double lateFeeRate, int checkoutHour) {
        if (basePrice == null || checkIn == null || actualCheckOut == null) return BigDecimal.ZERO;

        // Tính số ngày ở, ít nhất là 1 ngày
        long days = ChronoUnit.DAYS.between(checkIn.toLocalDate(), actualCheckOut.toLocalDate());
        if (days == 0) days = 1;

        BigDecimal total = basePrice.multiply(new BigDecimal(days));

        // Nếu trả phòng trễ hơn giờ quy đãịnh (checkoutHour + 2 tiếng ân hạn) thì cộng thêm phí phạt
        if (actualCheckOut.getHour() >= checkoutHour + 2) {
            total = total.add(basePrice.multiply(BigDecimal.valueOf(lateFeeRate)));
        }

        return total;
    }

    // Tính tiền thuế VAT (ví dụ vatRate = 0.08 cho 8% hoặc 0.1 cho 10%)
    public static BigDecimal calculateVAT(BigDecimal subtotal, double vatRate) {
        return subtotal.multiply(BigDecimal.valueOf(vatRate));
    }

    // Tính phí phụ thu nếu khách nhận phòng quá sớm (Early Check-in)
    public static BigDecimal calculateEarlyCheckInFee(BigDecimal basePrice, LocalDateTime checkIn, int standardCheckInHour, double earlyFeeRate) {
        if (basePrice == null || checkIn == null) return BigDecimal.ZERO;
        
        // Nếu nhận phòng sớm hơn giờ quy đãịnh 2 tiếng, tính thêm phí
        if (checkIn.getHour() < standardCheckInHour - 2) {
            return basePrice.multiply(BigDecimal.valueOf(earlyFeeRate));
        }
        
        return BigDecimal.ZERO;
    }
}
