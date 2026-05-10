package enums;

public enum TrangThaiNhanVien {
    DANG_LAM_VIEC("\u0110ang l\u00e0m vi\u1ec7c"),
    DA_NGHI("\u0110\u00e3 ngh\u1ec9"),
    NGHI_PHEP("Ngh\u1ec9 ph\u00e9p"),
    NGHI_VIEC("Ngh\u1ec9 vi\u1ec7c");

    private final String displayName;

    TrangThaiNhanVien(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
