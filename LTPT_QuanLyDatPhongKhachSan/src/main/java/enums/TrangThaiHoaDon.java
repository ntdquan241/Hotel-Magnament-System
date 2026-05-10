package enums;

public enum TrangThaiHoaDon {
    DA_THANH_TOAN("\u0110\u00e3 thanh to\u00e1n"),
    CHUA_THANH_TOAN("Ch\u01b0a thanh to\u00e1n"),
    DA_HUY("\u0110\u00e3 h\u1ee7y");

    private final String displayName;

    TrangThaiHoaDon(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
