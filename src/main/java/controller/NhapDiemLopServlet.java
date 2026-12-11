package controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.DiemForm;
import service.DiemService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;
@WebServlet({"/nhap-diem/lop", "/nhap-diem/chot"})
public class NhapDiemLopServlet extends TrangServlet {

    private final DiemService diemService = new DiemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("bang", diemService.bangDiemLop(Phien.taiKhoanId(req), ThamSo.id(req, "lopHocPhanId")));
        hien(req, resp, "diem/nhap");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
        String ve = "/nhap-diem/lop?lopHocPhanId=" + lopHocPhanId;
        if (req.getServletPath().equals("/nhap-diem/chot")) {
            diemService.chot(nguoiThucHienId, lopHocPhanId);
            return ve + "&tb=chot";
        }
        Map<Long, DiemForm> diem = docDiem(req);
        req.setAttribute("nhap", diem);
        diemService.luu(nguoiThucHienId, lopHocPhanId, diem);
        return ve + "&tb=luu";
    }

    private static Map<Long, DiemForm> docDiem(HttpServletRequest req) {
        Long[] dangKyIds = ThamSo.nhieuId(req, "dangKyId").toArray(Long[]::new);
        String[] diemQt = ThamSo.nhieuChuoi(req, "diemQt");
        String[] diemThi = ThamSo.nhieuChuoi(req, "diemThi");
        if (dangKyIds.length != diemQt.length || dangKyIds.length != diemThi.length) {
            throw new ThamSoSaiException();
        }
        Map<Long, DiemForm> diem = new LinkedHashMap<>();
        for (int i = 0; i < dangKyIds.length; i++) {
            diem.put(dangKyIds[i], new DiemForm(diemQt[i], diemThi[i]));
        }
        return diem;
    }
}
