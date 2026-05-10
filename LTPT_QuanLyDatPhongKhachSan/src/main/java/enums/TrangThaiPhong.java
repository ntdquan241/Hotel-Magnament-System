package enums;

public enum TrangThaiPhong {
    TRONG("Tr\u1ed1ng"),
    DANG_SU_DUNG("\u0110ang s\u1eed d\u1ee5ng"),
    DANG_DON_DEP("\u0110ang d\u1ecdn d\u1eb9p"),
    BAO_TRI("B\u1ea3o tr\u00ec"),
    DA_DAT_TRUOC("\u0110\u00e3 \u0111\u1eb7t tr\u01b0\u1edbc");

    private final String description;

    TrangThaiPhong(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
