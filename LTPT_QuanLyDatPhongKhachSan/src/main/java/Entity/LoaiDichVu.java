package Entity;

import java.io.Serializable;

public class LoaiDichVu implements Serializable {
    private static final long serialVersionUID = 1L;
    private String maLoaiDV;
    private String tenLoaiDV;

    public LoaiDichVu() {}
    public String getMaLoaiDV() { return maLoaiDV; }
    public void setMaLoaiDV(String maLoaiDV) { this.maLoaiDV = maLoaiDV; }
    public String getTenLoaiDV() { return tenLoaiDV; }
    public void setTenLoaiDV(String tenLoaiDV) { this.tenLoaiDV = tenLoaiDV; }
}
