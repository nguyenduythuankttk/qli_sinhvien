package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import util.Phien;

@WebServlet("/dang-xuat")
public class DangXuatServlet extends TrangServlet {

    @Override
    protected String xuLy(HttpServletRequest req) {
        Phien.dong(req);
        return "/dang-nhap";
    }
}
