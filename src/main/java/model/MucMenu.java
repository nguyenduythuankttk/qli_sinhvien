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
            new MucMenu("Lớp học", "", null, List.of(
                    muc("Mở lớp", "/lop-hoc-phan", Quyen.DANH_MUC_QUAN_LY),
                    muc("Lịch thi", "/lich-thi", Quyen.LICH_THI_QUAN_LY),
                    muc("Duyệt nghỉ", "/duyet-nghi", Quyen.BAO_NGHI_DUYET))),
            muc("Học bổng", "/hoc-bong", Quyen.HOC_BONG_QUAN_LY),
            muc("Thống kê", "/thong-ke", Quyen.THONG_KE_XEM),
            muc("Nhật ký", "/nhat-ky", Quyen.NHAT_KY_XEM),
            muc("Lịch", "/lich", Quyen.LICH_XEM),
            muc("Đăng ký", "/dang-ky", Quyen.DANG_KY_TIN_CHI),
            muc("Điểm", "/nhap-diem", Quyen.DIEM_NHAP),
            muc("Báo nghỉ", "/bao-nghi", Quyen.BAO_NGHI_GUI),
            muc("Điểm", "/bang-diem", Quyen.DIEM_XEM),
            muc("Học bổng", "/xin-hoc-bong", Quyen.HOC_BONG_NOP_DON),
            muc("Điểm danh", "/diem-danh", Quyen.DIEM_DANH),
            muc("Lịch thi", "/xem-lich-thi", Quyen.LICH_THI_XEM));

    public static List<MucMenu> cua(NguoiDung nguoiDung) {
        var ketQua = new java.util.ArrayList<MucMenu>();
        for (MucMenu muc : TAT_CA) {
            if (muc.con.isEmpty()) {
                if (nguoiDung.co(muc.quyen)) ketQua.add(muc);
            } else {
                var con = muc.con.stream().filter(m -> nguoiDung.co(m.quyen)).toList();
                if (!con.isEmpty()) ketQua.add(new MucMenu(muc.ten, muc.url, muc.quyen, con));
            }
        }
        return List.copyOf(ketQua);
    }

    private static MucMenu muc(String ten, String url, Quyen quyen) {
        return new MucMenu(ten, url, quyen, List.of());
    }
}
