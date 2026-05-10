package Util;

import java.rmi.Naming;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationTargetException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import DAO.*;

/**
 * Ngử cảnh Client: Cung cấp các DAO thông qua RMI Proxy.
 * Đảm bảo các lời gọi hàm từ GUI được chuyển tiếp an toàn tới Server.
 */
public class ClientContext {

    private static final Logger LOGGER = Logger.getLogger(ClientContext.class.getName());

    private static final String RMI_BASE_URL;
    static {
        Properties props = new Properties();
        try (InputStream in = ClientContext.class.getResourceAsStream("/db.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Kh\u00f4ng \u0111\u1ecdc \u0111\u01b0\u1ee3c db.properties, d\u00f9ng localhost:1099.", e);
        }
        String host = props.getProperty("rmi.host", "localhost");
        String port = props.getProperty("rmi.port", "1099");
        RMI_BASE_URL = "rmi://" + host + ":" + port + "/";
        LOGGER.info("RMI base URL: " + RMI_BASE_URL);
    }

    private static volatile PhongDAO          phongDAO;
    private static volatile KhachHangDAO      khachHangDAO;
    private static volatile DichVuDAO         dichVuDAO;
    private static volatile HoaDonDAO         hoaDonDAO;
    private static volatile ChiTietHoaDonDAO  chiTietHoaDonDAO;
    private static volatile ChiTietDichVuDAO  chiTietDichVuDAO;
    private static volatile KhuyenMaiDAO      khuyenMaiDAO;
    private static volatile DiaChiDAO         diaChiDAO;
    private static volatile PhieuDatPhongDAO  phieuDatPhongDAO;
    private static volatile TrangThaiPhongDAO trangThaiPhongDAO;
    private static volatile LoaiPhongDAO      loaiPhongDAO;
    private static volatile LoaiDichVuDAO     loaiDichVuDAO;
    private static volatile NhanVienDAO       nhanVienDAO;
    private static volatile TraCuuDAO         traCuuDAO;
    private static volatile LichLamViecDAO    lichLamViecDAO;
    private static volatile LichSuThaoTacDAO  lichSuThaoTacDAO;
    private static volatile ThongKeDAO        thongKeDAO;
    private static volatile ThongBaoDAO       thongBaoDAO;

    public static PhongDAO getPhongDAO() {
        if (phongDAO == null) synchronized(ClientContext.class) { if (phongDAO == null) phongDAO = proxy(PhongDAO.class, "PhongDAO"); }
        return phongDAO;
    }
    public static KhachHangDAO getKhachHangDAO() {
        if (khachHangDAO == null) synchronized(ClientContext.class) { if (khachHangDAO == null) khachHangDAO = proxy(KhachHangDAO.class, "KhachHangDAO"); }
        return khachHangDAO;
    }
    public static DichVuDAO getDichVuDAO() {
        if (dichVuDAO == null) synchronized(ClientContext.class) { if (dichVuDAO == null) dichVuDAO = proxy(DichVuDAO.class, "DichVuDAO"); }
        return dichVuDAO;
    }
    public static HoaDonDAO getHoaDonDAO() {
        if (hoaDonDAO == null) synchronized(ClientContext.class) { if (hoaDonDAO == null) hoaDonDAO = proxy(HoaDonDAO.class, "HoaDonDAO"); }
        return hoaDonDAO;
    }
    public static ChiTietHoaDonDAO getChiTietHoaDonDAO() {
        if (chiTietHoaDonDAO == null) synchronized(ClientContext.class) { if (chiTietHoaDonDAO == null) chiTietHoaDonDAO = proxy(ChiTietHoaDonDAO.class, "ChiTietHoaDonDAO"); }
        return chiTietHoaDonDAO;
    }
    public static ChiTietDichVuDAO getChiTietDichVuDAO() {
        if (chiTietDichVuDAO == null) synchronized(ClientContext.class) { if (chiTietDichVuDAO == null) chiTietDichVuDAO = proxy(ChiTietDichVuDAO.class, "ChiTietDichVuDAO"); }
        return chiTietDichVuDAO;
    }
    public static KhuyenMaiDAO getKhuyenMaiDAO() {
        if (khuyenMaiDAO == null) synchronized(ClientContext.class) { if (khuyenMaiDAO == null) khuyenMaiDAO = proxy(KhuyenMaiDAO.class, "KhuyenMaiDAO"); }
        return khuyenMaiDAO;
    }
    public static DiaChiDAO getDiaChiDAO() {
        if (diaChiDAO == null) synchronized(ClientContext.class) { if (diaChiDAO == null) diaChiDAO = proxy(DiaChiDAO.class, "DiaChiDAO"); }
        return diaChiDAO;
    }
    public static PhieuDatPhongDAO getPhieuDatPhongDAO() {
        if (phieuDatPhongDAO == null) synchronized(ClientContext.class) { if (phieuDatPhongDAO == null) phieuDatPhongDAO = proxy(PhieuDatPhongDAO.class, "PhieuDatPhongDAO"); }
        return phieuDatPhongDAO;
    }
    public static TrangThaiPhongDAO getTrangThaiPhongDAO() {
        if (trangThaiPhongDAO == null) synchronized(ClientContext.class) { if (trangThaiPhongDAO == null) trangThaiPhongDAO = proxy(TrangThaiPhongDAO.class, "TrangThaiPhongDAO"); }
        return trangThaiPhongDAO;
    }
    public static LoaiPhongDAO getLoaiPhongDAO() {
        if (loaiPhongDAO == null) synchronized(ClientContext.class) { if (loaiPhongDAO == null) loaiPhongDAO = proxy(LoaiPhongDAO.class, "LoaiPhongDAO"); }
        return loaiPhongDAO;
    }
    public static LoaiDichVuDAO getLoaiDichVuDAO() {
        if (loaiDichVuDAO == null) synchronized(ClientContext.class) { if (loaiDichVuDAO == null) loaiDichVuDAO = proxy(LoaiDichVuDAO.class, "LoaiDichVuDAO"); }
        return loaiDichVuDAO;
    }
    public static NhanVienDAO getNhanVienDAO() {
        if (nhanVienDAO == null) synchronized(ClientContext.class) { if (nhanVienDAO == null) nhanVienDAO = proxy(NhanVienDAO.class, "NhanVienDAO"); }
        return nhanVienDAO;
    }
    public static TraCuuDAO getTraCuuDAO() {
        if (traCuuDAO == null) synchronized(ClientContext.class) { if (traCuuDAO == null) traCuuDAO = proxy(TraCuuDAO.class, "TraCuuDAO"); }
        return traCuuDAO;
    }
    public static LichLamViecDAO getLichLamViecDAO() {
        if (lichLamViecDAO == null) synchronized(ClientContext.class) { if (lichLamViecDAO == null) lichLamViecDAO = proxy(LichLamViecDAO.class, "LichLamViecDAO"); }
        return lichLamViecDAO;
    }
    public static LichSuThaoTacDAO getLichSuThaoTacDAO() {
        if (lichSuThaoTacDAO == null) synchronized(ClientContext.class) { if (lichSuThaoTacDAO == null) lichSuThaoTacDAO = proxy(LichSuThaoTacDAO.class, "LichSuThaoTacDAO"); }
        return lichSuThaoTacDAO;
    }
    public static ThongKeDAO getThongKeDAO() {
        if (thongKeDAO == null) synchronized(ClientContext.class) { if (thongKeDAO == null) thongKeDAO = proxy(ThongKeDAO.class, "ThongKeDAO"); }
        return thongKeDAO;
    }
    public static ThongBaoDAO getThongBaoDAO() {
        if (thongBaoDAO == null) synchronized(ClientContext.class) { if (thongBaoDAO == null) thongBaoDAO = proxy(ThongBaoDAO.class, "ThongBaoDAO"); }
        return thongBaoDAO;
    }

    public static synchronized void resetAll() {
        phongDAO = null; khachHangDAO = null; dichVuDAO = null;
        hoaDonDAO = null; chiTietHoaDonDAO = null; chiTietDichVuDAO = null;
        khuyenMaiDAO = null; diaChiDAO = null; phieuDatPhongDAO = null;
        trangThaiPhongDAO = null; loaiPhongDAO = null; loaiDichVuDAO = null;
        nhanVienDAO = null; traCuuDAO = null; lichLamViecDAO = null;
        lichSuThaoTacDAO = null;
        thongKeDAO = null; thongBaoDAO = null;
        LOGGER.info("T\u1ea5t c\u1ea3 DAO proxy \u0111\u00e3 \u0111\u01b0\u1ee3c reset.");
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Object> stubCache = new java.util.concurrent.ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> iface, String serviceName) {
        return (T) Proxy.newProxyInstance(
            iface.getClassLoader(),
            new Class<?>[]{iface},
            (proxy, method, args) -> {
                try {
                    Object remote = stubCache.computeIfAbsent(serviceName, name -> {
                        try {
                            return Naming.lookup(RMI_BASE_URL + name);
                        } catch (Exception e) {
                            throw new RuntimeException("Kh\u00f4ng t\u00ecm th\u1ea5y stub RMI cho " + name, e);
                        }
                    });
                    return method.invoke(remote, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "RMI l\u1ed7i khi g\u1ecdi " + serviceName + "." + method.getName(), e);
                    throw new RuntimeException("Kh\u00f4ng k\u1ebft n\u1ed1i RMI: " + serviceName, e);
                }
            }
        );
    }
}
