package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HocKyForm;
import service.HocKyService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/hoc-ky", "/hoc-ky/them", "/hoc-ky/sua", "/hoc-ky/xoa"})
public class HocKyServlet extends TrangServlet {
    private final HocKyService service = new HocKyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/hoc-ky" -> {
                req.setAttribute("ds", service.danhSach(nguoiThucHienId, ThamSo.chuoi(req, "q")));
                hien(req, resp, "hoc-ky/danh-sach");
            }
            case "/hoc-ky/them" -> hienForm(req, resp);
            case "/hoc-ky/sua", "/hoc-ky/xoa" -> {
                long hocKyId = ThamSo.id(req, "hocKyId");
                req.setAttribute("hocKyId", hocKyId);
                macDinh(req, "form", HocKyForm.tu(service.lay(nguoiThucHienId, hocKyId)));
                hienForm(req, resp);
            }
            default -> throw new ThamSoSaiException();
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/hoc-ky/xoa")) {
            service.xoa(nguoiThucHienId, ThamSo.id(req, "hocKyId"));
            return "/hoc-ky?tb=xoa";
        }
        HocKyForm form = HocKyForm.tu(req);
        req.setAttribute("form", form);
        switch (req.getServletPath()) {
            case "/hoc-ky/them" -> service.them(nguoiThucHienId, form);
            case "/hoc-ky/sua" -> service.capNhat(nguoiThucHienId, ThamSo.id(req, "hocKyId"), form);
            default -> throw new ThamSoSaiException();
        }
        return "/hoc-ky?tb=luu";
    }

    private void hienForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        hien(req, resp, "hoc-ky/luu");
    }
}
