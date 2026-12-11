package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.HocBongService;
import util.Phien;

@WebServlet("/hoc-bong")
public class HocBongServlet extends TrangServlet {

    private final HocBongService hocBongService = new HocBongService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", hocBongService.danhSach(Phien.taiKhoanId(req)));
        hien(req, resp, "hoc-bong/danh-sach");
    }
}
