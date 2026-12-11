package model;

import java.util.List;

public record MucMenu(String ten, String url, Quyen quyen, List<MucMenu> con) {

    private static final List<MucMenu> TAT_CA = List.of(
            muc("Tài khoản", "/tai-khoan", Quyen.TAI_KHOAN_QUAN_LY),
            muc("Phân quyền", "/phan-quyen", Quyen.PHAN_QUYEN_QUAN_LY),
            muc("Sinh viên", "/sinh-vien", Quyen.SINH_VIEN_QUAN_LY),
            new MucMenu("Danh mục", "", Quyen.DANH_MUC_QUAN_LY, List.of(
                    muc("Khoa", "/khoa", Quyen.DANH_MUC_QUAN_LY),
                    muc("Lớp", "/lop", Quyen.DANH_MUC_QUAN_LY),
                    muc("Giảng viên", "/giang-vien", Quyen.DANH_MUC_QUAN_LY),
                    muc("Học phần", "/hoc-phan", Quyen.DANH_MUC_QUAN_LY),
                    muc("Phòng", "/phong", Quyen.DANH_MUC_QUAN_LY),
                    muc("Học kỳ", "/hoc-ky", Quyen.DANH_MUC_QUAN_LY))),
            muc("Mở lớp", "/lop-hoc-phan", Quyen.DANH_MUC_QUAN_LY),
            muc("Học bổng", "/hoc-bong", Quyen.HOC_BONG_QUAN_LY),
            muc("Duyệt nghỉ", "/duyet-nghi", Quyen.BAO_NGHI_DUYET),
            muc("Lịch", "/lich", Quyen.LICH_XEM),
            muc("Đăng ký", "/dang-ky", Quyen.DANG_KY_TIN_CHI),
            muc("Điểm", "/nhap-diem", Quyen.DIEM_NHAP),
            muc("Báo nghỉ", "/bao-nghi", Quyen.BAO_NGHI_GUI),
            muc("Điểm", "/bang-diem", Quyen.DIEM_XEM),
            muc("Học bổng", "/xin-hoc-bong", Quyen.HOC_BONG_NOP_DON));

    public static List<MucMenu> cua(NguoiDung nguoiDung) {
        return TAT_CA.stream().filter(muc -> nguoiDung.co(muc.quyen)).toList();
    }

    private static MucMenu muc(String ten, String url, Quyen quyen) {
        return new MucMenu(ten, url, quyen, List.of());
    }
}
