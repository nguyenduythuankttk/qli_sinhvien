package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.BaoNghiDao;
import dao.DayBuDao;
import dao.LichHocDao;
import dao.LopHocPhanDao;
import dao.NhatKyDao;
import dao.PhongHocDao;
import model.BaoNghiForm;
import model.BuoiBaoNghi;
import model.BuoiDayBu;
import model.DayBuForm;
import model.DonBaoNghi;
import model.LuaChon;
import model.Quyen;
import model.TrangThaiDon;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class BaoNghiService {
    private final BaoNghiDao dao = new BaoNghiDao();
    private final DayBuDao dayBuDao = new DayBuDao();
    private final LichHocDao lichDao = new LichHocDao();
    private final LopHocPhanDao lopDao = new LopHocPhanDao();
    private final NhatKyDao nhatKy = new NhatKyDao();
    private final ThongBaoService thongBao = new ThongBaoService();

    public record XemDuyet(DonBaoNghi don, int sinhVienTrung, boolean trungTaiNguyen) {
    }

    public record DeXuatBu(DonBaoNghi don, List<LuaChon> phong) {
    }

    public List<DonBaoNghi> cuaToi(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            return dao.cuaGiangVien(conn, nguoiThucHienId);
        });
    }

    public BuoiBaoNghi buoi(long nguoiThucHienId, long lichHocId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            return timBuoi(conn, nguoiThucHienId, lichHocId);
        });
    }

    public DonBaoNghi donCuaToi(long nguoiThucHienId, long baoNghiId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            return timDonCuaToi(conn, nguoiThucHienId, baoNghiId);
        });
    }

    public DeXuatBu deXuatBu(long nguoiThucHienId, long baoNghiId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            return new DeXuatBu(timDonCuaToi(conn, nguoiThucHienId, baoNghiId), new PhongHocDao().luaChon(conn));
        });
    }

    public List<DonBaoNghi> canDuyet(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_DUYET);
            return dao.canDuyet(conn);
        });
    }

    public XemDuyet xemDuyet(long nguoiThucHienId, long baoNghiId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_DUYET);
            DonBaoNghi don = timDon(conn, baoNghiId);
            if (don.bu() == null || !don.bu().trangThai().choDuyet()) {
                return new XemDuyet(don, 0, false);
            }
            return new XemDuyet(don, dayBuDao.demSinhVienTrung(conn, don.buoi().lopHocPhanId(), don.bu()),
                    trungTaiNguyen(conn, don, don.bu()));
        });
    }

    public long gui(long nguoiThucHienId, long lichHocId, BaoNghiForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            khoaLop(conn, timBuoi(conn, nguoiThucHienId, lichHocId));
            BuoiBaoNghi buoi = timBuoi(conn, nguoiThucHienId, lichHocId);
            LocalDate ngay = kiemTraNgayNghi(buoi, form);
            var donCu = dao.timTheoNgay(conn, nguoiThucHienId, lichHocId, ngay);
            if (donCu.isPresent()) {
                DonBaoNghi don = donCu.get();
                guiLaiDon(conn, nguoiThucHienId, don, ngay, form.lyDo());
                return don.id();
            }
            long baoNghiId = dao.them(conn, lichHocId, ngay, form.lyDo());
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "bao_nghi", baoNghiId);
            return baoNghiId;
        });
    }

    public void guiLai(long nguoiThucHienId, long baoNghiId, BaoNghiForm form) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            DonBaoNghi don = khoaDonCuaToi(conn, nguoiThucHienId, baoNghiId);
            guiLaiDon(conn, nguoiThucHienId, don, kiemTraNgayNghi(don.buoi(), form), form.lyDo());
        });
    }

    public void huy(long nguoiThucHienId, long baoNghiId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            DonBaoNghi don = khoaDonCuaToi(conn, nguoiThucHienId, baoNghiId);
            KiemTra.dung(don.trangThai().choDuyet(), "Đơn đã xử lý");
            KiemTra.motDong(dao.huy(conn, nguoiThucHienId, baoNghiId));
            nhatKy.ghi(conn, nguoiThucHienId, "HUY", "bao_nghi", baoNghiId);
        });
    }

    public long guiBu(long nguoiThucHienId, long baoNghiId, DayBuForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_GUI);
            DonBaoNghi don = khoaDonCuaToi(conn, nguoiThucHienId, baoNghiId);
            KiemTra.dung(don.trangThai().daDuyet(), "Đơn nghỉ chưa duyệt");
            BuoiDayBu cu = don.bu();
            KiemTra.dung(cu == null || cu.trangThai() == TrangThaiDon.TU_CHOI, "Đã gửi buổi bù");
            BuoiDayBu bu = form.duLieu();
            KiemTra.dung(bu.ngay().isAfter(don.ngay()) && bu.ngay().isAfter(LocalDate.now())
                    && !bu.ngay().isAfter(don.buoi().hocDen()), "Sai ngày bù");
            lichDao.khoaTaiNguyen(conn, don.buoi().giangVienId(), bu.phongId());
            KiemTra.dung(!trungTaiNguyen(conn, don, bu), "Trùng lịch phòng hoặc giảng viên");
            if (cu != null) {
                KiemTra.motDong(dayBuDao.guiLai(conn, nguoiThucHienId, cu.id(), bu));
                nhatKy.ghi(conn, nguoiThucHienId, "GUI_LAI", "day_bu", cu.id());
                return cu.id();
            }
            long dayBuId = dayBuDao.them(conn, baoNghiId, bu);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "day_bu", dayBuId);
            return dayBuId;
        });
    }

    public void duyetNghi(long nguoiThucHienId, long baoNghiId, boolean dongY) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_DUYET);
            DonBaoNghi don = khoaDon(conn, baoNghiId);
            KiemTra.dung(don.trangThai().choDuyet(), "Đơn đã xử lý");
            if (dongY) {
                KiemTra.dung(!don.ngay().isBefore(LocalDate.now()), "Ngày nghỉ đã qua");
            }
            KiemTra.motDong(dao.duyet(conn, nguoiThucHienId, baoNghiId, ketQua(dongY)));
            nhatKy.ghi(conn, nguoiThucHienId, dongY ? "DUYET" : "TU_CHOI", "bao_nghi", baoNghiId);
            if (dongY) {
                baoChoLop(conn, don, "Nghỉ học", don.ngay(), don.buoi().maLop() + " nghỉ ngày " + don.ngay());
            }
        });
    }

    public void duyetBu(long nguoiThucHienId, long baoNghiId, long dayBuId, boolean dongY, boolean chapNhanTrung) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.BAO_NGHI_DUYET);
            DonBaoNghi don = khoaDon(conn, baoNghiId);
            BuoiDayBu bu = don.bu();
            if (bu == null || bu.id() != dayBuId) {
                throw new KhongTimThayException();
            }
            KiemTra.dung(bu.trangThai().choDuyet(), "Buổi bù đã xử lý");
            if (dongY) {
                KiemTra.dung(!bu.ngay().isBefore(LocalDate.now()), "Ngày bù đã qua");
                lichDao.khoaTaiNguyen(conn, don.buoi().giangVienId(), bu.phongId());
                KiemTra.dung(!trungTaiNguyen(conn, don, bu), "Trùng lịch phòng hoặc giảng viên");
                int soTrung = dayBuDao.demSinhVienTrung(conn, don.buoi().lopHocPhanId(), bu);
                KiemTra.dung(soTrung == 0 || chapNhanTrung, "Có " + soTrung + " sinh viên trùng lịch");
            }
            KiemTra.motDong(dayBuDao.duyet(conn, nguoiThucHienId, dayBuId, ketQua(dongY)));
            nhatKy.ghi(conn, nguoiThucHienId, dongY ? "DUYET" : "TU_CHOI", "day_bu", dayBuId);
            if (dongY) {
                baoChoLop(conn, don, "Học bù", bu.ngay(), don.buoi().maLop() + " học bù ngày " + bu.ngay()
                        + ", tiết " + bu.tiet().batDau() + "–" + bu.tiet().ketThuc() + ", phòng " + bu.phong());
            }
        });
    }

    private static TrangThaiDon ketQua(boolean dongY) {
        return dongY ? TrangThaiDon.DA_DUYET : TrangThaiDon.TU_CHOI;
    }

    private static LocalDate kiemTraNgayNghi(BuoiBaoNghi buoi, BaoNghiForm form) {
        LocalDate ngay = KiemTra.ngay(form.ngay(), "ngày nghỉ");
        KiemTra.dung(ngay.isAfter(LocalDate.now()) && !ngay.isBefore(buoi.hocTu()) && !ngay.isAfter(buoi.hocDen()),
                "Ngày nghỉ phải trong học kỳ và ở tương lai");
        KiemTra.dung(ngay.getDayOfWeek().getValue() + 1 == buoi.thu(), "Ngày nghỉ không đúng lịch");
        KiemTra.batBuoc(form.lyDo(), 255, "lý do");
        return ngay;
    }

    private void guiLaiDon(Connection conn, long nguoiThucHienId, DonBaoNghi don, LocalDate ngay, String lyDo)
            throws SQLException {
        KiemTra.dung(don.trangThai().guiLai(), "Đã có đơn báo nghỉ");
        KiemTra.motDong(dao.guiLai(conn, nguoiThucHienId, don.id(), ngay, lyDo));
        nhatKy.ghi(conn, nguoiThucHienId, "GUI_LAI", "bao_nghi", don.id());
    }

    private BuoiBaoNghi timBuoi(Connection conn, long taiKhoanId, long lichHocId) throws SQLException {
        return dao.timBuoi(conn, taiKhoanId, lichHocId).orElseThrow(KhongTimThayException::new);
    }

    private DonBaoNghi timDonCuaToi(Connection conn, long taiKhoanId, long baoNghiId) throws SQLException {
        return dao.timCuaGiangVien(conn, taiKhoanId, baoNghiId).orElseThrow(KhongTimThayException::new);
    }

    private DonBaoNghi timDon(Connection conn, long baoNghiId) throws SQLException {
        return dao.tim(conn, baoNghiId).orElseThrow(KhongTimThayException::new);
    }

    private void khoaLop(Connection conn, BuoiBaoNghi buoi) throws SQLException {
        if (!lopDao.khoa(conn, buoi.lopHocPhanId())) {
            throw new KhongTimThayException();
        }
    }

    private DonBaoNghi khoaDonCuaToi(Connection conn, long nguoiThucHienId, long baoNghiId) throws SQLException {
        khoaLop(conn, timDonCuaToi(conn, nguoiThucHienId, baoNghiId).buoi());
        return timDonCuaToi(conn, nguoiThucHienId, baoNghiId);
    }

    private DonBaoNghi khoaDon(Connection conn, long baoNghiId) throws SQLException {
        khoaLop(conn, timDon(conn, baoNghiId).buoi());
        return timDon(conn, baoNghiId);
    }

    private boolean trungTaiNguyen(Connection conn, DonBaoNghi don, BuoiDayBu bu) throws SQLException {
        return lichDao.trungTaiNguyenNgay(conn, don.buoi().giangVienId(), bu.phongId(), bu.ngay(), bu.tiet(), bu.id());
    }

    private void baoChoLop(Connection conn, DonBaoNghi don, String tieuDe, LocalDate ngay, String noiDung)
            throws SQLException {
        thongBao.gui(conn, dao.sinhVienCuaLop(conn, don.buoi().lopHocPhanId()), tieuDe, noiDung, "/lich?ngay=" + ngay);
    }
}
