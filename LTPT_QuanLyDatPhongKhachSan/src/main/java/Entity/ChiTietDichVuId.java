package Entity;

import java.io.Serializable;
import java.util.Objects;

public class ChiTietDichVuId implements Serializable {
    private String maHD;
    private String maDV;
    private java.time.LocalDateTime thoiGianSuDung;

    public ChiTietDichVuId() {}

    public ChiTietDichVuId(String maHD, String maDV, java.time.LocalDateTime thoiGianSuDung) {
        this.maHD = maHD;
        this.maDV = maDV;
        this.thoiGianSuDung = thoiGianSuDung;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChiTietDichVuId that = (ChiTietDichVuId) o;
        return Objects.equals(maHD, that.maHD) && Objects.equals(maDV, that.maDV) && Objects.equals(thoiGianSuDung, that.thoiGianSuDung);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maHD, maDV, thoiGianSuDung);
    }
}

