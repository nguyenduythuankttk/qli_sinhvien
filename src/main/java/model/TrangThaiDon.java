package model;

public enum TrangThaiDon {
    CHO_DUYET("Chờ duyệt", ""), DA_DUYET("Đã duyệt", "nhan-tot"),
    TU_CHOI("Từ chối", "nhan-xau"), DA_HUY("Đã huỷ", "nhan-xau");

    private final String ten;
    private final String mau;

    TrangThaiDon(String ten, String mau) {
        this.ten = ten;
        this.mau = mau;
    }

    public String ten() {
        return ten;
    }

    public String mau() {
        return mau;
    }

    public boolean choDuyet() {
        return this == CHO_DUYET;
    }

    public boolean daDuyet() {
        return this == DA_DUYET;
    }

    public boolean guiLai() {
        return this == TU_CHOI || this == DA_HUY;
    }
}
