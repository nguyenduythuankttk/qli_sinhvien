package service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import dao.BaoNghiDao;
import dao.HocKyDao;
import dao.LichHocDao;
import dao.LichThiDao;
import dao.LopHocPhanDao;
import dao.NhatKyDao;
import dao.PhongHocDao;
import model.BuoiThi;
import model.LuaChon;
import model.Quyen;
import model.TietHoc;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class LichThiService {
    private final LichThiDao dao = new LichThiDao();
    private final LopHocPhanDao lopDao = new LopHocPhanDao();
    private final PhongHocDao phongDao = new PhongHocDao();
    private final LichHocDao lichDao = new LichHocDao();

    public record TrangXep(List<BuoiThi> lop, List<LuaChon> phong) {}

    public TrangXep quanLy(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.LICH_THI_QUAN_LY);
            return new TrangXep(dao.quanLy(conn), phongDao.luaChon(conn));
        });
    }

    public List<BuoiThi> cuaToi(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.LICH_THI_XEM);
            return dao.cuaToi(conn, nguoiThucHienId);
        });
    }

    public void xep(long nguoiThucHienId, long lopHocPhanId, long phongId, LocalDate ngay, TietHoc tiet) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.LICH_THI_QUAN_LY);
            if (!lopDao.khoa(conn, lopHocPhanId)) throw new KhongTimThayException();
            var lop = lopDao.tim(conn, lopHocPhanId).orElseThrow(KhongTimThayException::new);
            var ky = new HocKyDao().khoa(conn, lop.hocKyId()).orElseThrow(KhongTimThayException::new);
            KiemTra.dung(ngay.isAfter(LocalDate.now()) && ngay.isAfter(ky.ngayBatDau()), "Ngày thi không hợp lệ");
            lichDao.khoaTaiNguyen(conn, lop.giangVienId(), phongId);
            var phong = phongDao.tim(conn, phongId).orElseThrow(KhongTimThayException::new);
            KiemTra.dung(phong.sucChua() >= lopDao.siSo(conn, lopHocPhanId), "Phòng không đủ chỗ");
            KiemTra.dung(!lichDao.trungTaiNguyenNgay(conn, lop.giangVienId(), phongId, ngay, tiet, 0, lopHocPhanId),
                    "Trùng lịch");
            var nhan = new HashSet<>(new BaoNghiDao().sinhVienCuaLop(conn, lopHocPhanId));
            // Các học kỳ khác nhau vẫn có thể có chung sinh viên và ngày thi.
            for (long taiKhoanId : new java.util.TreeSet<>(nhan)) dao.khoaNguoiThi(conn, taiKhoanId);
            int soTrung = dao.trungSinhVien(conn, lopHocPhanId, ngay, tiet);
            KiemTra.dung(soTrung == 0, "Trùng lịch thi của " + soTrung + " sinh viên");
            long lichThiId = dao.luu(conn, lopHocPhanId, phongId, ngay, tiet);
            nhan.add(dao.taiKhoanGiangVien(conn, lop.giangVienId()));
            new ThongBaoService().gui(conn, nhan, "Lịch thi " + lop.ma(),
                    ngay + " · tiết " + tiet.batDau() + "–" + tiet.ketThuc() + " · " + phong.ma(), "/xem-lich-thi");
            new NhatKyDao().ghi(conn, nguoiThucHienId, "XEP_THI", "lich_thi", lichThiId);
        });
    }
}
