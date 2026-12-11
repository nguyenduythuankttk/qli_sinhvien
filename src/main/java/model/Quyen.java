package model;

import java.util.Optional;
import java.util.Set;

public enum Quyen {
    TAI_KHOAN_QUAN_LY("/tai-khoan"),
    PHAN_QUYEN_QUAN_LY("/phan-quyen"),
    SINH_VIEN_QUAN_LY("/sinh-vien"),
    DANH_MUC_QUAN_LY("/khoa", "/lop", "/giang-vien", "/hoc-phan", "/phong", "/hoc-ky", "/lop-hoc-phan"),
    HOC_BONG_QUAN_LY("/hoc-bong"),
    BAO_NGHI_DUYET("/duyet-nghi"),
    LICH_XEM("/lich"),
    DIEM_NHAP("/nhap-diem"),
    BAO_NGHI_GUI("/bao-nghi"),
    HO_SO_XEM("/ho-so"),
    DANG_KY_TIN_CHI("/dang-ky"),
    DIEM_XEM("/bang-diem"),
    HOC_BONG_NOP_DON("/xin-hoc-bong"),
    NHAT_KY_XEM("/nhat-ky"),
    DIEM_DANH("/diem-danh"),
    LICH_THI_QUAN_LY("/lich-thi"),
    LICH_THI_XEM("/xem-lich-thi"),
    THONG_KE_XEM("/thong-ke");

    private final Set<String> duongDan;

    Quyen(String... duongDan) {
        this.duongDan = Set.of(duongDan);
    }

    public static Optional<Quyen> cuaDuongDan(String goc) {
        for (Quyen quyen : values()) {
            if (quyen.duongDan.contains(goc)) {
                return Optional.of(quyen);
            }
        }
        return Optional.empty();
    }
}
