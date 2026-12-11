# Kế hoạch: Website hỗ trợ công tác đào tạo

- **Nhóm:** 3 người, gọi là **A**, **B** và **C** (thay bằng tên thật)
- **Thời gian:** 4 tuần, 14/12/2026 đến 10/01/2027
- **Khối lượng:** 69 giờ mỗi người
- **Hiện tại (11/12/2026):** phần của A và B đã gộp vào `main`, chỉ còn báo cáo. Bốn tuần tới dành cho phần của C.

## 1. Phạm vi

| Vai trò | Làm được gì |
|---|---|
| **Admin** | Quản lý tài khoản, gán quyền cho vai trò, xem nhật ký |
| **Đào tạo** | Quản lý sinh viên, danh mục, lớp học phần, học bổng, lịch thi, duyệt nghỉ và dạy bù, xem thống kê |
| **Giảng viên** | Xem lịch dạy và lịch thi, điểm danh, nhập điểm, báo nghỉ, đề xuất dạy bù |
| **Sinh viên** | Xem lịch học, lịch thi và số tiết vắng, đăng ký tín chỉ, xem điểm, nộp đơn học bổng, nhận thông báo |

**Không làm trong đợt này:** học phí, tự động xếp thời khoá biểu, gửi email, nhập/xuất Excel.

## 2. Công nghệ

| Thành phần | Lựa chọn |
|---|---|
| Web | JSP + Servlet (`jakarta.servlet`), Tomcat 11, cổng 8081 |
| CSDL | MySQL/MariaDB của XAMPP, tên `quanly_daotao` |
| Kết nối | JDBC, `mysql-connector-j` 8.4.0 |
| Hiển thị | JSTL 3.0 + EL, không viết Java trong JSP |
| Mật khẩu | `jbcrypt` 0.4 |
| Build | Maven, Java 17, đóng gói `war` |
| Test | JUnit 5.11 |

- `mysqli` là thư viện của PHP. Java dùng **JDBC**, CSDL MySQL vẫn giữ nguyên.
- Cổng MySQL có thể khác nhau (máy này là 3307, máy khác thường là 3306). Cấu hình để trong `db.properties`, không đưa lên Git; trên Git chỉ có `db.properties.example`.

## 3. Kiến trúc

```
Trình duyệt → Filter → Servlet → Service → DAO → MySQL
                          ↓
                         JSP
```

| Tầng | Nhiệm vụ | Không được làm |
|---|---|---|
| Filter | Kiểm tra đăng nhập, quyền theo URL, CSRF | Xử lý nghiệp vụ |
| Servlet | Đọc tham số, gọi service, chọn JSP | Viết SQL |
| Service | Kiểm tra quyền, nghiệp vụ, transaction | Đọc `request`, `session` |
| DAO | Chạy SQL bằng `PreparedStatement` | Tự mở kết nối |

```
QuanLyDaoTao_JSP/
├── pom.xml
├── database/            schema.sql, seed.sql
└── src/
    ├── main/java/       controller, service, dao, model, filter, util
    ├── main/resources/  db.properties.example
    ├── main/webapp/
    │   ├── css/style.css
    │   └── WEB-INF/views/   chung/ và mỗi module một thư mục
    └── test/java/
```

## 4. Quy tắc truyền ID

Đây là quy tắc bắt buộc, áp dụng cho mọi service.

1. **Mọi hàm service nhận ID trực tiếp qua tham số**, theo thứ tự cố định: `nguoiThucHienId`, rồi ID đối tượng, rồi dữ liệu.
2. **`nguoiThucHienId` luôn lấy từ session**, không bao giờ lấy từ form hay URL.
3. **Session chỉ lưu `taiKhoanId` và token CSRF.** Không lưu "sinh viên đang sửa" hay "lớp đang chọn", vì mở hai tab sẽ ghi nhầm đối tượng.
4. **Không lưu ID vào biến của Servlet hay Service.** Một Servlet phục vụ nhiều người cùng lúc, biến dùng chung sẽ lẫn ID giữa các người dùng.
5. **Form không chứa ID.** Lớp `SinhVienForm` chỉ có dữ liệu; ID đi riêng.
6. **Đặt tên đầy đủ:** `sinhVienId`, `lopHocPhanId`, `baoNghiId`. Không dùng `id` chung chung.
7. **Câu `UPDATE`/`DELETE` phải có ID trong `WHERE`** và kiểm tra đúng 1 dòng bị tác động. Khác 1 thì huỷ transaction.
8. **Dữ liệu cá nhân phải kiểm tra chủ sở hữu ngay trong SQL.**

> ID gửi từ trình duyệt có thể bị sửa. Truyền thẳng ID chỉ chống nhầm đối tượng; quy tắc 2 và 8 mới chống người dùng cố tình đổi ID.

**Mẫu chung cho cả nhóm:**

```java
@WebServlet("/sinh-vien/sua")
public class SuaSinhVienServlet extends HttpServlet {
    private final SinhVienService sinhVienService = new SinhVienService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long sinhVienId = ThamSo.id(req, "sinhVienId");
        sinhVienService.capNhat(nguoiThucHienId, sinhVienId, SinhVienForm.tu(req));
        resp.sendRedirect(req.getContextPath() + "/sinh-vien/chi-tiet?sinhVienId=" + sinhVienId);
    }
}
```

```java
public void capNhat(long nguoiThucHienId, long sinhVienId, SinhVienForm form) {
    Db.giaoDich(conn -> {
        PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
        if (sinhVienDao.capNhat(conn, sinhVienId, form) != 1) {
            throw new KhongTimThayException();
        }
        nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "sinh_vien", sinhVienId);
    });
}
```

Dữ liệu của riêng một người, ví dụ giảng viên huỷ đơn báo nghỉ:

```sql
UPDATE bao_nghi bn
JOIN lich_hoc lh       ON lh.id = bn.lich_hoc_id
JOIN lop_hoc_phan lhp  ON lhp.id = lh.lop_hoc_phan_id
JOIN giang_vien gv     ON gv.id = lhp.giang_vien_id
SET bn.trang_thai = 'DA_HUY'
WHERE bn.id = ? AND gv.tai_khoan_id = ? AND bn.trang_thai = 'CHO_DUYET'
```

## 5. Phân quyền

Quyền lưu trong CSDL: `tai_khoan` → `vai_tro` → `vai_tro_quyen` → `quyen`. Admin bật/tắt quyền trên giao diện, không cần sửa code.

| Quyền | URL | Admin | Đào tạo | GV | SV |
|---|---|:-:|:-:|:-:|:-:|
| `TAI_KHOAN_QUAN_LY` | `/tai-khoan/*` | ✔ | | | |
| `PHAN_QUYEN_QUAN_LY` | `/phan-quyen/*` | ✔ | | | |
| `SINH_VIEN_QUAN_LY` | `/sinh-vien/*` | | ✔ | | |
| `DANH_MUC_QUAN_LY` | `/khoa/*` `/lop/*` `/giang-vien/*` `/hoc-phan/*` `/phong/*` `/hoc-ky/*` `/lop-hoc-phan/*` | | ✔ | | |
| `HOC_BONG_QUAN_LY` | `/hoc-bong/*` | | ✔ | | |
| `BAO_NGHI_DUYET` | `/duyet-nghi/*` | | ✔ | | |
| `LICH_XEM` | `/lich/*` | | | ✔ | ✔ |
| `DIEM_NHAP` | `/nhap-diem/*` | | | ✔ | |
| `BAO_NGHI_GUI` | `/bao-nghi/*` | | | ✔ | |
| `HO_SO_XEM` | `/ho-so/*` | | | | ✔ |
| `DANG_KY_TIN_CHI` | `/dang-ky/*` | | | | ✔ |
| `DIEM_XEM` | `/bang-diem/*` | | | | ✔ |
| `HOC_BONG_NOP_DON` | `/xin-hoc-bong/*` | | | | ✔ |
| `NHAT_KY_XEM` (C) | `/nhat-ky/*` | ✔ | | | |
| `DIEM_DANH` (C) | `/diem-danh/*` | | | ✔ | |
| `LICH_THI_QUAN_LY` (C) | `/lich-thi/*` | | ✔ | | |
| `LICH_THI_XEM` (C) | `/xem-lich-thi/*` | | | ✔ | ✔ |
| `THONG_KE_XEM` (C) | `/thong-ke/*` | | ✔ | | |

- **Không cần đăng nhập:** `/dang-nhap`, `/css/*`.
- **Chỉ cần đăng nhập:** `/trang-chu`, `/thong-bao/*`, `/doi-mat-khau`, `/dang-xuat`.
- **URL không có trong danh sách thì chặn.**

**Kiểm tra ba lớp:**

1. Filter kiểm tra quyền theo URL. Quyền đọc lại từ CSDL mỗi request nên thu hồi có hiệu lực ngay.
2. Service kiểm tra lại quyền bằng `PhanQuyen.yeuCau(...)`.
3. SQL kiểm tra chủ sở hữu đối với dữ liệu của giảng viên và sinh viên.

**Kết quả khi vi phạm:** thiếu quyền trả về **403**; ID không tồn tại hoặc không phải của mình trả về **404**.

**Bảo vệ thêm:** đổi session ID ngay khi đăng nhập. Mọi thao tác ghi dùng `POST` kèm token CSRF. Admin không tự khoá tài khoản mình và không gỡ được `PHAN_QUYEN_QUAN_LY` khỏi vai trò Admin.

## 6. Cơ sở dữ liệu

Bảng nào có cột `id` thì đó là khoá chính tự tăng kiểu `BIGINT`. Bảng mã `utf8mb4`, engine InnoDB, có đủ khoá ngoại.

**Người A phụ trách (12 bảng)**

| Bảng | Cột chính | Ràng buộc |
|---|---|---|
| `vai_tro` | id, ma, ten | `ma` duy nhất |
| `quyen` | id, ma, ten | `ma` duy nhất |
| `vai_tro_quyen` | vai_tro_id, quyen_id | khoá chính gồm 2 cột |
| `tai_khoan` | id, ten_dang_nhap, mat_khau_hash, vai_tro_id, trang_thai | `ten_dang_nhap` duy nhất |
| `nhat_ky` | id, tai_khoan_id, hanh_dong, ten_bang, doi_tuong_id, luc | chỉ thêm, không sửa |
| `khoa` | id, ma, ten | `ma` duy nhất |
| `lop` | id, ma, ten, khoa_id | `ma` duy nhất |
| `sinh_vien` | id, tai_khoan_id, ma_sv, ho_ten, ngay_sinh, gioi_tinh, email, sdt, lop_id, trang_thai | `tai_khoan_id`, `ma_sv` duy nhất |
| `giang_vien` | id, tai_khoan_id, ma_gv, ho_ten, email, khoa_id | `tai_khoan_id`, `ma_gv` duy nhất |
| `diem` | dang_ky_id, diem_qt, diem_thi | khoá chính `dang_ky_id`, `DECIMAL(3,1)`, từ 0 đến 10 |
| `hoc_bong` | id, ten, hoc_ky_id, so_tien, so_suat, gpa4_toi_thieu, tin_chi_toi_thieu, han_nop | `so_suat` > 0, `gpa4_toi_thieu` từ 0 đến 4 |
| `don_hoc_bong` | id, hoc_bong_id, sinh_vien_id, gpa4_luc_nop, gpa10_luc_nop, trang_thai, nguoi_duyet_id, duyet_luc | (`hoc_bong_id`, `sinh_vien_id`) duy nhất |

**Người B phụ trách (10 bảng)**

| Bảng | Cột chính | Ràng buộc |
|---|---|---|
| `hoc_ky` | id, ten, ngay_bat_dau, ngay_ket_thuc, dk_mo_luc, dk_dong_luc, tin_chi_toi_da | ngày bắt đầu < ngày kết thúc |
| `hoc_phan` | id, ma, ten, so_tin_chi, khoa_id, hoc_phan_truoc_id | `ma` duy nhất |
| `phong_hoc` | id, ma, suc_chua | `ma` duy nhất |
| `lop_hoc_phan` | id, ma, hoc_phan_id, hoc_ky_id, giang_vien_id, si_so_toi_da, da_chot_diem | `ma` duy nhất |
| `lich_hoc` | id, lop_hoc_phan_id, phong_id, thu, tiet_bat_dau, tiet_ket_thuc | `thu` từ 2 đến 8 (8 là Chủ nhật), tiết từ 1 đến 12 |
| `dang_ky` | id, sinh_vien_id, lop_hoc_phan_id, dang_ky_luc | (`sinh_vien_id`, `lop_hoc_phan_id`) duy nhất |
| `bao_nghi` | id, lich_hoc_id, ngay_nghi, ly_do, trang_thai, nguoi_duyet_id | (`lich_hoc_id`, `ngay_nghi`) duy nhất |
| `day_bu` | id, bao_nghi_id, phong_id, ngay_bu, tiet_bat_dau, tiet_ket_thuc, trang_thai, nguoi_duyet_id | `bao_nghi_id` duy nhất |
| `thong_bao` | id, tieu_de, noi_dung, lien_ket, tao_luc | |
| `thong_bao_nhan` | thong_bao_id, tai_khoan_id, doc_luc | khoá chính gồm 2 cột đầu |

**Người C phụ trách (3 bảng mới)**

| Bảng | Cột chính | Ràng buộc |
|---|---|---|
| `buoi_diem_danh` | id, lop_hoc_phan_id, ngay, tiet_bat_dau, tiet_ket_thuc | (`lop_hoc_phan_id`, `ngay`, `tiet_bat_dau`) duy nhất |
| `diem_danh` | buoi_diem_danh_id, dang_ky_id, trang_thai (`CO_MAT`, `VANG`, `CO_PHEP`) | khoá chính gồm 2 cột đầu |
| `lich_thi` | id, lop_hoc_phan_id, phong_id, ngay_thi, tiet_bat_dau, tiet_ket_thuc | `lop_hoc_phan_id` duy nhất |

C thêm bảng và 5 quyền mới vào `schema.sql`, `seed.sql`, `Quyen.java`, rồi sửa `CsdlMauIT` thành 25 bảng, 18 quyền. Gộp xong, cả nhóm xoá CSDL cũ và nạp lại.

## 7. Nghiệp vụ chính

**Đăng ký tín chỉ.** Kiểm tra lần lượt, sai ở đâu báo ở đó:

1. Đang trong thời gian đăng ký
2. Sinh viên đang học
3. Chưa đăng ký học phần này trong kỳ
4. Đã qua học phần trước (nếu có)
5. Không trùng lịch
6. Không vượt số tín chỉ tối đa
7. Lớp còn chỗ

Huỷ đăng ký: chỉ trong thời gian đăng ký và chưa có điểm.

**Điểm.** Giảng viên chỉ nhập thang 10. Hệ thống tự quy đổi, không lưu điểm quy đổi trong CSDL.

1. Điểm tổng = quá trình × 40% + thi × 60%, làm tròn 1 chữ số thập phân.
2. Tra bảng theo điểm đã làm tròn:

| Thang 10 | Điểm chữ | Thang 4 | Kết quả |
|---|:-:|:-:|---|
| 8.5 – 10 | A | 4 | Đạt |
| 7.0 – 8.4 | B | 3 | Đạt |
| 5.5 – 6.9 | C | 2 | Đạt |
| 4.0 – 5.4 | D | 1 | Đạt |
| 0 – 3.9 | F | 0 | Không đạt |

3. GPA học kỳ = Σ(điểm × tín chỉ) / Σ tín chỉ, tính riêng cho thang 10 và thang 4, làm tròn 2 chữ số. Chỉ tính lớp đã chốt điểm, kể cả môn F.

- Giảng viên chốt điểm xong thì không sửa được nữa.
- Tính bằng `BigDecimal`, không dùng `double`, để điểm sát mốc không bị lệch.
- Quy đổi nằm ở một lớp duy nhất là `QuyDoiDiem`; bảng điểm, học bổng và điều kiện học phần trước cùng gọi lớp này.
- Bảng điểm của sinh viên có 5 cột: Học phần, TC, Hệ 10, Hệ 4, Chữ.

**Học bổng.** Xét theo GPA thang 4 của một học kỳ. Bằng nhau thì xếp theo GPA thang 10.

```
Đào tạo tạo học bổng → SV đủ điều kiện nộp đơn → xếp theo GPA → duyệt → SV nhận thông báo
Đơn: CHO_DUYET → DAT | KHONG_DAT
```

**Báo nghỉ và dạy bù.**

```
GV báo nghỉ → Đào tạo duyệt → SV nhận thông báo
            → GV đề xuất buổi bù → Đào tạo duyệt → SV nhận thông báo
Báo nghỉ: CHO_DUYET → DA_DUYET | TU_CHOI | DA_HUY
Dạy bù:   CHO_DUYET → DA_DUYET | TU_CHOI
```

- Ngày nghỉ phải ở tương lai, trong học kỳ và đúng thứ của lịch học.
- Mỗi buổi nghỉ có tối đa một buổi bù. Đơn bị từ chối hoặc đã huỷ thì sửa và gửi lại chính đơn đó.
- Buổi bù trùng phòng hoặc trùng giảng viên thì chặn. Trùng lịch sinh viên thì hiện số người bị trùng để Đào tạo quyết định.

**Điểm danh.**

- Giảng viên chỉ điểm danh lớp của mình, cho buổi hôm nay hoặc đã qua. Buổi đã duyệt nghỉ thì không điểm danh, buổi bù đã duyệt thì có.
- Mặc định cả lớp có mặt, giảng viên chỉ bấm người vắng. Lớp đã chốt điểm thì không sửa được nữa.
- Tỉ lệ vắng = số tiết vắng không phép / tổng số tiết theo lịch của cả học kỳ. **Trên 20%** thì hiện nhãn `Cấm thi`.
- Nhãn chỉ để cảnh báo. Hệ thống không tự sửa điểm.

**Lịch thi.** Mỗi lớp học phần có một buổi thi. Kiểm tra lần lượt:

1. Ngày thi ở tương lai và sau ngày bắt đầu học kỳ
2. Phòng đủ chỗ cho số sinh viên đã đăng ký
3. Phòng và giảng viên không trùng buổi học, buổi bù hay buổi thi khác
4. Không có sinh viên nào phải thi hai môn cùng giờ

Lưu xong thì sinh viên và giảng viên của lớp nhận thông báo. Ngược lại, xếp lịch học hay buổi bù cũng phải tránh buổi thi, nên C thêm `lich_thi` vào các hàm kiểm tra trùng trong `LichHocDao`.

**Thống kê.** Xem theo từng học kỳ. Tỉ lệ đạt chỉ tính lớp đã chốt điểm. Đạt hay không đạt phải gọi `QuyDoiDiem`, không viết lại mốc điểm trong SQL.

**Tránh ghi đè khi nhiều người thao tác cùng lúc.** `Db.giaoDich` dùng mức `READ COMMITTED`. Trước khi đếm, khoá dòng cha bằng `SELECT ... FOR UPDATE`:

| Thao tác | Khoá theo thứ tự |
|---|---|
| Đăng ký tín chỉ | `sinh_vien` → `lop_hoc_phan` |
| Duyệt học bổng | `hoc_bong` |
| Duyệt dạy bù | `giang_vien` → `phong_hoc` |
| Lưu điểm danh | `lop_hoc_phan` |
| Xếp lịch thi | `hoc_ky` → `giang_vien` → `phong_hoc` |

## 8. Giao diện

```
┌──────────────────────────────────────────────┐
│ ĐÀO TẠO    Lịch  Đăng ký  Điểm       🔔3  An │  xanh dương, chữ trắng
├──────────────────────────────────────────────┤
│  Đăng ký                        12 / 24 TC   │
│  ┌────────┬────────────┬─────┬─────┬───────┐ │
│  │ Mã     │ Học phần   │ Lịch│ Chỗ │       │ │
│  │ WEB01  │ Web        │ T2  │ 5   │ [Chọn]│ │
│  └────────┴────────────┴─────┴─────┴───────┘ │
├──────────────────────────────────────────────┤
│               ĐẠI HỌC · 2026                 │  xanh dương, chữ trắng
└──────────────────────────────────────────────┘
```

| Thành phần | Quy định |
|---|---|
| Header, footer | nền `#0D47A1`, chữ `#FFFFFF`, đậm (tương phản 8.6:1) |
| Nền trang | `#FFFFFF`, khung phụ `#F3F7FC` |
| Nút chính | nền `#1565C0`, chữ trắng, cao 48px |
| Duyệt / Từ chối | `#2E7D32` / `#C62828`, chữ trắng |
| Cỡ chữ | nội dung 18px, menu 20px, tiêu đề 32px |

**Quy tắc ít chữ:**

- Menu và nút dùng 1 đến 2 từ: `Lưu`, `Thêm`, `Duyệt`, `Đăng ký`.
- Mỗi trang có một tiêu đề, không có đoạn giới thiệu.
- Bảng tối đa 5 cột, chi tiết để ở trang riêng.
- Thông báo lỗi một câu ngắn: `Trùng lịch`, `Hết chỗ`, `Quá tín chỉ`.
- Trạng thái hiện bằng nhãn màu kèm chữ.
- Menu hiện theo quyền, mỗi vai trò tối đa 5 mục.

| Vai trò | Menu |
|---|---|
| Admin | Tài khoản · Phân quyền · Nhật ký |
| Đào tạo | Sinh viên · Danh mục · Lớp học · Học bổng · Thống kê |
| Giảng viên | Lịch · Điểm · Báo nghỉ · Điểm danh · Lịch thi |
| Sinh viên | Lịch · Đăng ký · Điểm · Học bổng · Lịch thi |

`Danh mục` là menu thả xuống: Khoa, Lớp, Giảng viên, Học phần, Phòng, Học kỳ. Sinh viên bấm vào tên mình để mở hồ sơ.

`Lớp học` cũng là menu thả xuống: Mở lớp, Lịch thi, Duyệt nghỉ. Ba mục này thuộc ba quyền khác nhau, mà `MucMenu.cua` hiện chỉ lọc mục cha, nên C phải sửa để lọc cả mục con.

Sinh viên xem số tiết vắng ngay trên trang Lịch thi, gồm 5 cột: Học phần, Ngày, Tiết, Phòng, Vắng.

## 9. Phân công

Chia theo **chức năng trọn vẹn**: mỗi người tự làm từ CSDL đến giao diện phần của mình. Cả ba đều nắm đủ JSP, Servlet, SQL khi bảo vệ và ít phải chờ nhau.

### Người A: Phân quyền, sinh viên, điểm, học bổng

| Mã | Việc | Giờ | Hoàn thành khi |
|---|---|:-:|---|
| A1 ✔ | `pom.xml`, khung dự án, `schema.sql`, `seed.sql`, `Db` | 8 | Máy B chạy được dự án và CSDL mẫu |
| A2 ✔ | Đăng nhập, đăng xuất, đổi mật khẩu, filter quyền, CSRF, `Phien`, `ThamSo`, `PhanQuyen`, nhật ký | 10 | 4 vai trò đăng nhập được; sai quyền ra 403 |
| A3 ✔ | Quản lý tài khoản, màn hình bật/tắt quyền | 8 | Gỡ quyền xong, người dùng bị chặn ngay |
| A4 ✔ | Khoa, lớp, giảng viên | 6 | Thêm, sửa, tìm; không xoá được khi đang dùng |
| A5 ✔ | Quản lý sinh viên, hồ sơ cá nhân | 8 | Đào tạo quản lý hết; SV chỉ xem hồ sơ mình |
| A6 ✔ | Nhập điểm, chốt điểm, quy đổi điểm chữ và thang 4, bảng điểm | 8 | GV chỉ nhập lớp mình; SV thấy đúng điểm chữ và 2 loại GPA |
| A7 ✔ | Học bổng: tạo, nộp đơn, xếp hạng, duyệt | 14 | Không duyệt vượt số suất |
| A8 | Kiểm thử chéo phần của B (đã có test), báo cáo | 7 | Nộp được báo cáo |
| | **Tổng** | **69** | |

### Người B: Giao diện, đăng ký tín chỉ, báo nghỉ, dạy bù

| Mã | Việc | Giờ | Hoàn thành khi |
|---|---|:-:|---|
| B1 ✔ | Giao diện chung: header, footer, `style.css`, bảng, form, nhãn, trang chủ, trang lỗi | 8 | Đúng mục 8, xem tốt trên điện thoại |
| B2 ✔ | Học phần, phòng học, học kỳ | 8 | Thêm, sửa, tìm đủ 3 danh mục |
| B3 ✔ | Lớp học phần, xếp lịch, trang lịch tuần | 10 | Không xếp trùng phòng, trùng giảng viên |
| B4 ✔ | Đăng ký và huỷ tín chỉ | 12 | Đủ 7 điều kiện; 2 người tranh 1 chỗ chỉ 1 người được |
| B5 ✔ | Thông báo: gửi, đếm chưa đọc, đánh dấu đã đọc | 6 | A gọi được để báo kết quả học bổng |
| B6 ✔ | Báo nghỉ, dạy bù, duyệt, hiện trên lịch tuần | 16 | Duyệt xong, SV của lớp thấy thông báo và lịch mới |
| B7 ✔ | Kiểm thử chéo phần của A, hướng dẫn cài đặt, slide, kịch bản demo | 9 | Xong danh sách mục 12 |
| | **Tổng** | **69** | |

### Người C: Điểm danh, lịch thi, thống kê, nhật ký

Xếp theo thứ tự làm. C1 và C2 giúp C làm quen code trước khi viết chức năng mới.

| Mã | Việc | Giờ | Hoàn thành khi |
|---|---|:-:|---|
| C1 | GitHub Actions: mỗi PR tự chạy `mvn verify` với MySQL 8 | 3 | PR có dấu ✔ xanh; test hỏng thì báo đỏ |
| C2 | Viết test cho 7 service của B chưa có test riêng: báo nghỉ, học kỳ, học phần, lịch tuần, lớp học phần, phòng, thông báo | 9 | Mỗi service có file `*IT`; lỗi tìm được đã sửa |
| C3 | Trang nhật ký cho Admin: lọc theo tài khoản và ngày, phân trang, chỉ xem | 6 | Đào tạo sửa sinh viên xong, Admin thấy ngay dòng mới |
| C4 | Điểm danh, tỉ lệ vắng, nhãn cấm thi | 16 | GV chỉ điểm danh lớp mình; vắng quá 20% thì hiện `Cấm thi` |
| C5 | Lịch thi: xếp, chặn trùng, thông báo, trang xem cho GV và SV | 16 | Không trùng phòng, không SV nào thi 2 môn cùng giờ |
| C6 | Thống kê cho Đào tạo: số sinh viên, số lớp, tỉ lệ đạt từng học phần | 10 | Số liệu khớp khi tính tay trên dữ liệu mẫu |
| C7 | Cập nhật README, slide, kịch bản demo cho phần mới; chạy thử toàn bộ như người dùng | 9 | Demo trọn 4 vai trò không lỗi |
| | **Tổng** | **69** | |

**C bắt đầu từ đâu:** làm theo README để chạy dự án, đọc mục 4 và mục 5, rồi xem `KhoaServlet` → `KhoaService` → `KhoaDao` → `views/khoa/` để nắm một chức năng trọn vẹn.

### Phần dùng chung giữa ba người

Chốt tên hàm trong ngày đầu, sau đó không tự ý đổi.

**Thêm một trang mới:** khai báo đường dẫn và quyền trong `model/Quyen.java`, thêm một dòng vào `model/MucMenu.java`, rồi làm theo mẫu `KhoaServlet`, `LuuKhoaServlet` và `views/khoa/`.

| Người làm | Hàm | Người dùng |
|---|---|---|
| A | `Db.doc`, `Db.giaoDich`, `Db.giaoDichTraVe` | B, C |
| A | `Phien.taiKhoanId(req)` | B, C |
| A | `ThamSo.id(req, tenThamSo)` | B, C |
| A | `PhanQuyen.yeuCau(conn, taiKhoanId, quyen)` | B, C |
| A | `SinhVienDao.timIdTheoTaiKhoan(conn, taiKhoanId)` | B |
| A | `GiangVienDao.timIdTheoTaiKhoan(conn, taiKhoanId)` | B |
| A | `DiemDao.daDat(conn, sinhVienId, hocPhanId)` | B |
| A | `QuyDoiDiem` | C |
| B | `chung/header.jsp`, `chung/footer.jsp`, `style.css` | A, C |
| B | `ThongBaoService.gui(conn, Set<Long> taiKhoanIds, tieuDe, noiDung, lienKet)` | A, C |
| B | `BaoNghiDao.sinhVienCuaLop(conn, lopHocPhanId)` | C |
| B | `LichHocDao.khoaTaiNguyen(...)`, `LichHocDao.trungTaiNguyenNgay(...)` | C |
| B | `HocKyDao.khoa(conn, hocKyId)` | C |

## 10. Tiến độ

| Tuần | Người C | Người A | Người B | Mốc cuối tuần |
|---|---|---|---|---|
| **1** (14/12 – 20/12) | C1, C2, C3 | Xem lại C1, C3 | Xem lại C2 | PR tự chạy test; Admin xem được nhật ký |
| **2** (21/12 – 27/12) | C4 | Xem lại C4, viết báo cáo | Góp phần B vào báo cáo | GV điểm danh, SV thấy số tiết vắng |
| **3** (28/12 – 03/01) | C5 | Viết báo cáo | Xem lại C5 | Xếp được lịch thi không trùng |
| **4** (04/01 – 10/01) | C6, C7 | Xem lại C6, nộp báo cáo | Duyệt lại slide và demo | Hết lỗi nặng, sẵn sàng demo |

**Để không phải chờ nhau:**

- C đưa 3 bảng mới và 5 quyền mới vào một PR riêng trong tuần 1, trước khi làm C3, để cả nhóm chỉ nạp lại CSDL một lần.
- C4 đến C6 dùng hàm có sẵn của A và B, không phải chờ ai viết thêm.
- Lỗi C tìm thấy ở C2 thì người viết phần đó sửa. Lỗi nhỏ thì C sửa luôn, người viết xem lại.

## 11. Quy ước làm việc

**Code**

- **Hạn chế chú thích.** Đặt tên rõ nghĩa thay cho giải thích. Chỉ chú thích khi có lý do mà đọc code không thấy được, tối đa một dòng.
- Không để lại code bị comment, không viết Javadoc cho getter/setter.
- Tên tiếng Việt không dấu: lớp `SinhVienService`, hàm `capNhat`, bảng `sinh_vien`, URL `/sinh-vien`.
- JSP in dữ liệu người dùng bằng `<c:out>` để chống chèn mã.
- SQL chỉ dùng `PreparedStatement`, không nối chuỗi.

**Git**

- Nhánh `main` luôn chạy được. Mỗi việc một nhánh: `c3-nhat-ky`, `c4-diem-danh`.
- Ít nhất một người khác xem lại trước khi gộp, kiểm tra trước hết mục 4 và mục 5.
- A phụ trách `schema.sql`, `seed.sql`, `pom.xml`, filter. B phụ trách `style.css`, header, footer. C được sửa khi cần, nhưng PR đó phải do người phụ trách duyệt.
- Họp 15 phút vào thứ Hai và thứ Năm.

## 12. Kiểm thử

**Unit test (JUnit):** kiểm tra trùng lịch, quy đổi điểm (đủ các mốc 4.0, 5.5, 7.0, 8.5), tính GPA, xếp hạng học bổng, tỉ lệ vắng (đúng 20% và trên 20%).

**Kiểm thử chéo:** tình huống 1 đến 18 đã có test tự động, đối chiếu trong [kịch bản demo](docs/KICH_BAN_DEMO.md). Phần của C, từ 19 đến 28, cũng phải có test và do người xem lại ở mục 10 kiểm.

| # | Tình huống | Kết quả đúng |
|:-:|---|---|
| 1 | Chưa đăng nhập, mở `/sinh-vien` | Về trang đăng nhập |
| 2 | SV mở `/sinh-vien` | 403 |
| 3 | GV đổi `lopHocPhanId` trên URL sang lớp người khác | 404 |
| 4 | GV huỷ `baoNghiId` của người khác | 404, dữ liệu không đổi |
| 5 | Mở 2 tab sửa 2 sinh viên, lưu tab mở trước | Chỉ sinh viên ở tab đó thay đổi |
| 6 | SV chèn thêm `sinhVienId` của bạn vào form đăng ký | Vẫn đăng ký cho chính mình |
| 7 | Thiếu ID, ID là chữ hoặc số âm | 400 |
| 8 | Gửi form không có token CSRF | 403 |
| 9 | Admin gỡ quyền khi người dùng đang đăng nhập | Bị chặn ở lần bấm kế tiếp |
| 10 | 2 SV cùng đăng ký chỗ cuối | 1 người được, 1 người `Hết chỗ` |
| 11 | SV đăng ký 2 lớp trùng tiết | `Trùng lịch` |
| 12 | Duyệt học bổng khi đã đủ suất | Chặn |
| 13 | Đề xuất dạy bù vào phòng đang có lớp | Chặn |
| 14 | Duyệt báo nghỉ | Chỉ SV của lớp đó nhận thông báo |
| 15 | Nhập `<script>` vào họ tên | Hiện thành chữ, không chạy |
| 16 | Nhập quá trình 8.0, thi 8.8 | Tổng 8.5, chữ A, thang 4 là 4 |
| 17 | Nhập quá trình 8.0, thi 8.7 | Tổng 8.4, chữ B, thang 4 là 3 |
| 18 | 2 đơn học bổng bằng GPA thang 4 | GPA thang 10 cao hơn xếp trước |
| 19 | GV đổi `lopHocPhanId` để điểm danh lớp người khác | 404, không lưu gì |
| 20 | Chèn `dangKyId` của lớp khác vào form điểm danh | 404, không lưu gì |
| 21 | Điểm danh buổi đã duyệt nghỉ, hoặc buổi ở tương lai | Chặn |
| 22 | SV vắng đúng 20%, rồi vắng thêm một buổi | Chưa cấm, sau đó hiện `Cấm thi` |
| 23 | Xếp thi vào phòng đang có buổi học, buổi bù hoặc buổi thi | `Trùng lịch` |
| 24 | Xếp 2 môn thi cùng giờ có chung sinh viên | Chặn, báo số sinh viên bị trùng |
| 25 | Đề xuất dạy bù vào phòng đang có buổi thi | Chặn |
| 26 | Đào tạo mở `/nhat-ky` | 403 |
| 27 | Admin gỡ quyền duyệt nghỉ của Đào tạo | Mục Duyệt nghỉ biến mất khỏi menu Lớp học |
| 28 | Thống kê học kỳ chưa chốt lớp nào | Bảng tỉ lệ đạt hiện `Trống`, không lỗi |

**Một việc được coi là xong khi:** chạy đúng, đủ quy tắc ID, đúng giao diện mục 8, có test, đã có người xem lại, đã gộp vào `main`.

## 13. Rủi ro

| Rủi ro | Cách xử lý |
|---|---|
| C trễ tiến độ | Bỏ theo thứ tự: C6, rồi trang lịch thi của GV. Không bỏ C2 |
| Các máy khác cổng, khác dữ liệu | `db.properties` riêng, dùng chung `schema.sql` và `seed.sql` |
| Đổi cấu trúc bảng giữa chừng | C chốt 3 bảng mới trong tuần 1; đổi sau đó phải cả ba đồng ý |
| Gộp code bị xung đột | Gộp nhánh nhỏ, ít nhất 2 lần mỗi tuần |

## 14. Đã chốt

1. Thời hạn 4 tuần, 14/12/2026 đến 10/01/2027.
2. Bốn vai trò: Admin, Đào tạo, Giảng viên, Sinh viên. Đào tạo quản lý luôn học bổng.
3. Nhập điểm thang 10, quy đổi thêm điểm chữ A, B, C, D, F và GPA thang 4.
4. Học bổng xét theo GPA của một học kỳ, sinh viên tự nộp đơn.

**Nên đối chiếu với quy chế của trường:** bảng quy đổi điểm, tỉ lệ 40/60, cách xếp hạng học bổng, mốc cấm thi 20% và việc vắng có phép có tính hay không, ở mục 7.
