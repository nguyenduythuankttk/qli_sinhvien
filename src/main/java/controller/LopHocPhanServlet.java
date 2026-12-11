package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.LichHocForm;
import model.LopHocPhanForm;
import service.LopHocPhanService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/lop-hoc-phan", "/lop-hoc-phan/them", "/lop-hoc-phan/sua", "/lop-hoc-phan/xoa",
        "/lop-hoc-phan/lich", "/lop-hoc-phan/lich/them", "/lop-hoc-phan/lich/xoa"})
public class LopHocPhanServlet extends TrangServlet {
    private final LopHocPhanService service = new LopHocPhanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/lop-hoc-phan" -> {
                req.setAttribute("ds", service.danhSach(nguoiThucHienId, ThamSo.chuoi(req, "q")));
                hien(req, resp, "lop-hoc-phan/danh-sach");
            }
            case "/lop-hoc-phan/them", "/lop-hoc-phan/sua", "/lop-hoc-phan/xoa" -> {
                if (!req.getServletPath().endsWith("/them")) {
                    long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
                    req.setAttribute("lopHocPhanId", lopHocPhanId);
                    var chiTiet = service.chiTiet(nguoiThucHienId, lopHocPhanId);
                    macDinh(req, "form", LopHocPhanForm.tu(chiTiet.lop()));
                }
                req.setAttribute("luaChon", service.luaChon(nguoiThucHienId));
                hien(req, resp, "lop-hoc-phan/luu");
            }
            case "/lop-hoc-phan/lich", "/lop-hoc-phan/lich/them", "/lop-hoc-phan/lich/xoa" -> {
                long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
                req.setAttribute("chiTiet", service.chiTiet(nguoiThucHienId, lopHocPhanId));
                hien(req, resp, "lop-hoc-phan/lich");
            }
            default -> throw new ThamSoSaiException();
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/lop-hoc-phan/them" -> {
                LopHocPhanForm form = LopHocPhanForm.tu(req);
                req.setAttribute("form", form);
                long lopHocPhanId = service.them(nguoiThucHienId, form);
                return duongDanLich(lopHocPhanId);
            }
            case "/lop-hoc-phan/sua" -> {
                LopHocPhanForm form = LopHocPhanForm.tu(req);
                req.setAttribute("form", form);
                service.capNhat(nguoiThucHienId, ThamSo.id(req, "lopHocPhanId"), form);
                return "/lop-hoc-phan?tb=luu";
            }
            case "/lop-hoc-phan/xoa" -> {
                service.xoa(nguoiThucHienId, ThamSo.id(req, "lopHocPhanId"));
                return "/lop-hoc-phan?tb=xoa";
            }
            case "/lop-hoc-phan/lich/them" -> {
                long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
                LichHocForm form = LichHocForm.tu(req);
                req.setAttribute("form", form);
                service.themLich(nguoiThucHienId, lopHocPhanId, form);
                return duongDanLich(lopHocPhanId);
            }
            case "/lop-hoc-phan/lich/xoa" -> {
                long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
                service.xoaLich(nguoiThucHienId, lopHocPhanId, ThamSo.id(req, "lichHocId"));
                return duongDanLich(lopHocPhanId);
            }
            default -> throw new ThamSoSaiException();
        }
    }

    private static String duongDanLich(long lopHocPhanId) {
        return "/lop-hoc-phan/lich?lopHocPhanId=" + lopHocPhanId + "&tb=luu";
    }
}
