package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.GiangVienService;
import util.Phien;
import util.ThamSo;

@WebServlet("/giang-vien")
public class GiangVienServlet extends TrangServlet {

    private final GiangVienService giangVienService = new GiangVienService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", giangVienService.danhSach(Phien.taiKhoanId(req), ThamSo.chuoi(req, "q")));
        hien(req, resp, "giang-vien/danh-sach");
    }
}
