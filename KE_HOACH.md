# Kế hoạch: Website hỗ trợ công tác đào tạo

- **Nhóm:** 2 người, gọi là **A** và **B** (thay bằng tên thật)
- **Thời gian:** 4 tuần, 14/12/2026 đến 10/01/2027
- **Khối lượng:** 69 giờ mỗi người, khoảng 17 giờ/tuần

## 1. Phạm vi

| Vai trò | Làm được gì |
|---|---|
| **Admin** | Quản lý tài khoản, gán quyền cho vai trò |
| **Đào tạo** | Quản lý sinh viên, danh mục, lớp học phần, học bổng, duyệt nghỉ và dạy bù |
| **Giảng viên** | Xem lịch dạy, nhập điểm, báo nghỉ, đề xuất dạy bù |
| **Sinh viên** | Xem lịch, đăng ký tín chỉ, xem điểm, nộp đơn học bổng, nhận thông báo |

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

**Tránh ghi đè khi nhiều người thao tác cùng lúc.** `Db.giaoDich` dùng mức `READ COMMITTED`. Trước khi đếm, khoá dòng cha bằng `SELECT ... FOR UPDATE`:

| Thao tác | Khoá theo thứ tự |
|---|---|
| Đăng ký tín chỉ | `sinh_vien` → `lop_hoc_phan` |
| Duyệt học bổng | `hoc_bong` |
| Duyệt dạy bù | `giang_vien` → `phong_hoc` |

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
| Admin | Tài khoản · Phân quyền |
| Đào tạo | Sinh viên · Danh mục · Mở lớp · Học bổng · Duyệt nghỉ |
| Giảng viên | Lịch · Điểm · Báo nghỉ |
| Sinh viên | Lịch · Đăng ký · Điểm · Học bổng |

`Danh mục` là menu thả xuống: Khoa, Lớp, Giảng viên, Học phần, Phòng, Học kỳ. `Mở lớp` dẫn tới `/lop-hoc-phan`. Sinh viên bấm vào tên mình để mở hồ sơ.

## 9. Phân công

Chia theo **chức năng trọn vẹn**: mỗi người tự làm từ CSDL đến giao diện phần của mình. Cả hai đều nắm đủ JSP, Servlet, SQL khi bảo vệ và ít phải chờ nhau.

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
| A8 | Kiểm thử chéo phần của B, báo cáo | 7 | Xong danh sách mục 12 |
| | **Tổng** | **69** | |

### Người B: Giao diện, đăng ký tín chỉ, báo nghỉ, dạy bù

| Mã | Việc | Giờ | Hoàn thành khi |
|---|---|:-:|---|
| B1 | Giao diện chung: header, footer, `style.css`, bảng, form, nhãn, trang chủ, trang lỗi | 8 | Đúng mục 8, xem tốt trên điện thoại |
| B2 | Học phần, phòng học, học kỳ | 8 | Thêm, sửa, tìm đủ 3 danh mục |
| B3 | Lớp học phần, xếp lịch, trang lịch tuần | 10 | Không xếp trùng phòng, trùng giảng viên |
| B4 | Đăng ký và huỷ tín chỉ | 12 | Đủ 7 điều kiện; 2 người tranh 1 chỗ chỉ 1 người được |
| B5 | Thông báo: gửi, đếm chưa đọc, đánh dấu đã đọc | 6 | A gọi được để báo kết quả học bổng |
| B6 | Báo nghỉ, dạy bù, duyệt, hiện trên lịch tuần | 16 | Duyệt xong, SV của lớp thấy thông báo và lịch mới |
| B7 | Kiểm thử chéo phần của A, hướng dẫn cài đặt, slide, kịch bản demo | 9 | Xong danh sách mục 12 |
| | **Tổng** | **69** | |

### Phần dùng chung giữa hai người

Chốt tên hàm trong ngày đầu, sau đó không tự ý đổi.

**A đã làm sẵn bản đầu cho B**, vì A3 đến A7 cần dùng. B tiếp quản và hoàn thiện:

- B1: `views/chung/*`, `css/style.css`.
- B5: `ThongBaoService.gui` và `ThongBaoDao`. Chưa có trang xem thông báo và số chưa đọc.
- Menu nằm trong `model/MucMenu.java`. B làm xong trang nào thì thêm một dòng ở đó, đường dẫn và quyền đã khai báo sẵn trong `model/Quyen.java`.
- Trang mới làm theo mẫu `KhoaServlet`, `LuuKhoaServlet` và `views/khoa/`.

| Người làm | Hàm | Người dùng |
|---|---|---|
| A | `Db.doc`, `Db.giaoDich`, `Db.giaoDichTraVe` | B |
| A | `Phien.taiKhoanId(req)` | B |
| A | `ThamSo.id(req, tenThamSo)` | B |
| A | `PhanQuyen.yeuCau(conn, taiKhoanId, quyen)` | B |
| A | `SinhVienDao.timIdTheoTaiKhoan(conn, taiKhoanId)` | B |
| A | `GiangVienDao.timIdTheoTaiKhoan(conn, taiKhoanId)` | B |
| A | `DiemDao.daDat(conn, sinhVienId, hocPhanId)` | B |
| B | `chung/header.jsp`, `chung/footer.jsp`, `style.css` | A |
| B | `ThongBaoService.gui(conn, Set<Long> taiKhoanIds, tieuDe, noiDung, lienKet)` | A |

## 10. Tiến độ

| Tuần | Người A | Người B | Mốc cuối tuần |
|---|---|---|---|
| **1** (14/12 – 20/12) | A1, A2 | B1, B2 | 4 vai trò đăng nhập, thấy đúng menu |
| **2** (21/12 – 27/12) | A3, A4, A5 | B3, B4 | SV đăng ký được tín chỉ |
| **3** (28/12 – 03/01) | A6, A7 | B5, B6 | Học bổng và dạy bù chạy trọn luồng |
| **4** (04/01 – 10/01) | A8 | B7 | Hết lỗi nặng, sẵn sàng demo |

**Để không phải chờ nhau:**

- A hoàn thành A1 trước hết ngày 15/12. Trong lúc đó B làm B1, chỉ cần HTML và CSS.
- `seed.sql` có sẵn sinh viên, lớp học phần, đăng ký và điểm, nên A làm học bổng được cả khi B4 chưa xong.
- B làm B5 trước B6, vì cả B6 và A7 đều gửi thông báo.
- Trong lúc chờ A6, `DiemDao.daDat` được A viết sớm ở tuần 2 để B hoàn thành B4.

## 11. Quy ước làm việc

**Code**

- **Hạn chế chú thích.** Đặt tên rõ nghĩa thay cho giải thích. Chỉ chú thích khi có lý do mà đọc code không thấy được, tối đa một dòng.
- Không để lại code bị comment, không viết Javadoc cho getter/setter.
- Tên tiếng Việt không dấu: lớp `SinhVienService`, hàm `capNhat`, bảng `sinh_vien`, URL `/sinh-vien`.
- JSP in dữ liệu người dùng bằng `<c:out>` để chống chèn mã.
- SQL chỉ dùng `PreparedStatement`, không nối chuỗi.

**Git**

- Nhánh `main` luôn chạy được. Mỗi việc một nhánh: `a5-sinh-vien`, `b4-dang-ky`.
- Người kia xem lại trước khi gộp, kiểm tra trước hết mục 4 và mục 5.
- Chỉ A sửa `schema.sql`, `pom.xml`, filter. Chỉ B sửa `style.css`, header, footer. Cần đổi thì nhắn người phụ trách.
- Họp 15 phút vào thứ Hai và thứ Năm.

## 12. Kiểm thử

**Unit test (JUnit):** kiểm tra trùng lịch, quy đổi điểm (đủ các mốc 4.0, 5.5, 7.0, 8.5), tính GPA, xếp hạng học bổng.

**Kiểm thử chéo: A kiểm phần của B, B kiểm phần của A.**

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

**Một việc được coi là xong khi:** chạy đúng, đủ quy tắc ID, đúng giao diện mục 8, người kia đã xem lại, đã gộp vào `main`.

## 13. Rủi ro

| Rủi ro | Cách xử lý |
|---|---|
| Trễ tiến độ | Bỏ theo thứ tự: điều kiện học phần trước, đếm SV trùng lịch khi bù. Không bỏ phân quyền |
| Hai máy khác cổng, khác dữ liệu | `db.properties` riêng, dùng chung `schema.sql` và `seed.sql` |
| Đổi cấu trúc bảng giữa chừng | Chốt CSDL trong tuần 1; đổi sau đó phải cả hai đồng ý |
| Gộp code bị xung đột | Gộp nhánh nhỏ, ít nhất 2 lần mỗi tuần |

## 14. Đã chốt

1. Thời hạn 4 tuần, 14/12/2026 đến 10/01/2027.
2. Bốn vai trò: Admin, Đào tạo, Giảng viên, Sinh viên. Đào tạo quản lý luôn học bổng.
3. Nhập điểm thang 10, quy đổi thêm điểm chữ A, B, C, D, F và GPA thang 4.
4. Học bổng xét theo GPA của một học kỳ, sinh viên tự nộp đơn.

**Nên đối chiếu với quy chế của trường:** bảng quy đổi điểm, tỉ lệ 40/60 và cách xếp hạng học bổng ở mục 7.
