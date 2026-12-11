package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.KhoaForm;
import service.KhoaService;
import util.Phien;
import util.ThamSo;

@WebServlet({"/khoa/them", "/khoa/sua", "/khoa/xoa"})
public class LuuKhoaServlet extends TrangServlet {

    private final KhoaService khoaService = new KhoaService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (!req.getServletPath().equals("/khoa/them")) {
            long khoaId = ThamSo.id(req, "khoaId");
            KhoaForm hienTai = KhoaForm.tu(khoaService.lay(nguoiThucHienId, khoaId));
            req.setAttribute("khoaId", khoaId);
            macDinh(req, "form", hienTai);
        }
        hien(req, resp, "khoa/luu");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/khoa/xoa")) {
            khoaService.xoa(nguoiThucHienId, ThamSo.id(req, "khoaId"));
            return "/khoa?tb=xoa";
        }
        KhoaForm form = KhoaForm.tu(req);
        req.setAttribute("form", form);
        if (req.getServletPath().equals("/khoa/them")) {
            khoaService.them(nguoiThucHienId, form);
        } else {
            khoaService.capNhat(nguoiThucHienId, ThamSo.id(req, "khoaId"), form);
        }
        return "/khoa?tb=luu";
    }
}
