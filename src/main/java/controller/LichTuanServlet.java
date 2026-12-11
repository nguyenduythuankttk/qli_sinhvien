package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.LichTuanService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet("/lich")
public class LichTuanServlet extends TrangServlet {
    private final LichTuanService service = new LichTuanService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String giaTri = ThamSo.chuoi(req, "ngay");
        try {
            LocalDate ngay = giaTri.isEmpty() ? LocalDate.now() : LocalDate.parse(giaTri);
            if (ngay.getYear() < 1001 || ngay.getYear() > 9998) {
                throw new ThamSoSaiException();
            }
            req.setAttribute("lich", service.lich(Phien.taiKhoanId(req), ngay));
            hien(req, resp, "lich/tuan");
        } catch (DateTimeParseException e) {
            throw new ThamSoSaiException();
        }
    }
}
