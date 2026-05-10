package Entity;

import java.io.Serializable;
import java.util.Objects;

public class ChiTietHoaDonId implements Serializable {
    private String maHD;
    private String maPhong;
    private java.time.LocalDateTime ngayNhanPhong;

    public ChiTietHoaDonId() {}

    public ChiTietHoaDonId(String maHD, String maPhong, java.time.LocalDateTime ngayNhanPhong) {
        this.maHD = maHD;
        this.maPhong = maPhong;
        this.ngayNhanPhong = ngayNhanPhong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietHoaDonId that = (ChiTietHoaDonId) o;
        return Objects.equals(maHD, that.maHD) && Objects.equals(maPhong, that.maPhong) && Objects.equals(ngayNhanPhong, that.ngayNhanPhong);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maHD, maPhong, ngayNhanPhong);
    }
}

