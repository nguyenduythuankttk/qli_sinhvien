package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.TaiKhoanForm;
import service.TaiKhoanService;
import util.Phien;
@WebServlet("/tai-khoan/them")
public class ThemTaiKhoanServlet extends TrangServlet {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("vaiTro", taiKhoanService.vaiTroChonDuoc(Phien.taiKhoanId(req)));
        hien(req, resp, "tai-khoan/them");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        TaiKhoanForm form = TaiKhoanForm.tu(req);
        req.setAttribute("form", form);
        taiKhoanService.them(Phien.taiKhoanId(req), form);
        return "/tai-khoan?tb=luu";
    }
}
