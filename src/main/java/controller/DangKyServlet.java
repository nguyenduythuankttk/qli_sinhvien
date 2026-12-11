package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.DangKyService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/dang-ky", "/dang-ky/them", "/dang-ky/huy"})
public class DangKyServlet extends TrangServlet {
    private final DangKyService service = new DangKyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("trang", service.danhSach(Phien.taiKhoanId(req), hocKyId(req)));
        hien(req, resp, "dang-ky/danh-sach");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        Long hocKyId = hocKyId(req);
        String thongBao = switch (req.getServletPath()) {
            case "/dang-ky/them" -> {
                service.dangKy(nguoiThucHienId, ThamSo.id(req, "lopHocPhanId"));
                yield "luu";
            }
            case "/dang-ky/huy" -> {
                service.huy(nguoiThucHienId, ThamSo.id(req, "dangKyId"));
                yield "xoa";
            }
            default -> throw new ThamSoSaiException();
        };
        return "/dang-ky?tb=" + thongBao + (hocKyId == null ? "" : "&hocKyId=" + hocKyId);
    }

    private static Long hocKyId(HttpServletRequest req) {
        return req.getParameter("hocKyId") == null ? null : ThamSo.id(req, "hocKyId");
    }
}
