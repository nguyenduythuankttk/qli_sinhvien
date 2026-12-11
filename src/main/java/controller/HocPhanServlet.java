package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HocPhanForm;
import service.HocPhanService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/hoc-phan", "/hoc-phan/them", "/hoc-phan/sua", "/hoc-phan/xoa"})
public class HocPhanServlet extends TrangServlet {
    private final HocPhanService service = new HocPhanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/hoc-phan" -> {
                req.setAttribute("ds", service.danhSach(nguoiThucHienId, ThamSo.chuoi(req, "q")));
                hien(req, resp, "hoc-phan/danh-sach");
            }
            case "/hoc-phan/them" -> hienForm(req, resp, nguoiThucHienId);
            case "/hoc-phan/sua", "/hoc-phan/xoa" -> {
                long hocPhanId = ThamSo.id(req, "hocPhanId");
                req.setAttribute("hocPhanId", hocPhanId);
                macDinh(req, "form", HocPhanForm.tu(service.lay(nguoiThucHienId, hocPhanId)));
                hienForm(req, resp, nguoiThucHienId);
            }
            default -> throw new ThamSoSaiException();
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/hoc-phan/xoa")) {
            service.xoa(nguoiThucHienId, ThamSo.id(req, "hocPhanId"));
            return "/hoc-phan?tb=xoa";
        }
        HocPhanForm form = HocPhanForm.tu(req);
        req.setAttribute("form", form);
        switch (req.getServletPath()) {
            case "/hoc-phan/them" -> service.them(nguoiThucHienId, form);
            case "/hoc-phan/sua" -> service.capNhat(nguoiThucHienId, ThamSo.id(req, "hocPhanId"), form);
            default -> throw new ThamSoSaiException();
        }
        return "/hoc-phan?tb=luu";
    }

    private void hienForm(HttpServletRequest req, HttpServletResponse resp, long nguoiThucHienId)
            throws ServletException, IOException {
        req.setAttribute("luaChon", service.luaChon(nguoiThucHienId));
        hien(req, resp, "hoc-phan/luu");
    }
}
