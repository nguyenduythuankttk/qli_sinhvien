package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.PhongHocForm;
import service.PhongHocService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/phong", "/phong/them", "/phong/sua", "/phong/xoa"})
public class PhongHocServlet extends TrangServlet {
    private final PhongHocService service = new PhongHocService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/phong" -> {
                req.setAttribute("ds", service.danhSach(nguoiThucHienId, ThamSo.chuoi(req, "q")));
                hien(req, resp, "phong/danh-sach");
            }
            case "/phong/them" -> hienForm(req, resp);
            case "/phong/sua", "/phong/xoa" -> {
                long phongId = ThamSo.id(req, "phongId");
                req.setAttribute("phongId", phongId);
                macDinh(req, "form", PhongHocForm.tu(service.lay(nguoiThucHienId, phongId)));
                hienForm(req, resp);
            }
            default -> throw new ThamSoSaiException();
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/phong/xoa")) {
            service.xoa(nguoiThucHienId, ThamSo.id(req, "phongId"));
            return "/phong?tb=xoa";
        }
        PhongHocForm form = PhongHocForm.tu(req);
        req.setAttribute("form", form);
        switch (req.getServletPath()) {
            case "/phong/them" -> service.them(nguoiThucHienId, form);
            case "/phong/sua" -> service.capNhat(nguoiThucHienId, ThamSo.id(req, "phongId"), form);
            default -> throw new ThamSoSaiException();
        }
        return "/phong?tb=luu";
    }

    private void hienForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        hien(req, resp, "phong/luu");
    }
}
