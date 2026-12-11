package util;

import java.sql.SQLException;

public class LoiCsdlException extends RuntimeException {

    private static final int TRUNG_KHOA = 1062;
    private static final int DANG_DUOC_DUNG = 1451;
    private static final int THAM_CHIEU_KHONG_CO = 1452;

    private final int maLoi;

    public LoiCsdlException(SQLException nguyenNhan) {
        super(nguyenNhan.getMessage(), nguyenNhan);
        maLoi = nguyenNhan.getErrorCode();
    }

    public String loiNhapLieu() {
        return switch (maLoi) {
            case TRUNG_KHOA -> "Đã tồn tại";
            case DANG_DUOC_DUNG -> "Đang được dùng";
            case THAM_CHIEU_KHONG_CO -> "Lựa chọn không tồn tại";
            default -> throw this;
        };
    }
}
