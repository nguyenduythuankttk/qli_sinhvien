package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.TaiKhoanService;
import util.Phien;
import util.ThamSo;

@WebServlet("/doi-mat-khau")
public class DoiMatKhauServlet extends TrangServlet {

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        hien(req, resp, "tai-khoan/doi-mat-khau");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        taiKhoanService.doiMatKhau(Phien.taiKhoanId(req),
                ThamSo.matKhau(req, "matKhauCu"), ThamSo.matKhau(req, "matKhauMoi"), ThamSo.matKhau(req, "nhapLai"));
        return "/trang-chu?tb=luu";
    }
}
