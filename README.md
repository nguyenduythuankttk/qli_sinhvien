# Quản lý đào tạo (JSP / Servlet)

Kế hoạch và quy tắc chung: [KE_HOACH.md](KE_HOACH.md)

[Kịch bản demo và đối chiếu kiểm thử](docs/KICH_BAN_DEMO.md)

[Slide bảo vệ và demo](docs/Quan-ly-dao-tao-demo.pptx)

**Cần có:** JDK 17 trở lên, Maven, Tomcat 11, XAMPP (MySQL đang bật).

## Cài đặt

**1. Tạo CSDL.** Trong phpMyAdmin, Import lần lượt `database/schema.sql` rồi `database/seed.sql`. Hoặc trên máy Mac:

```bash
/Applications/XAMPP/xamppfiles/bin/mysql -u root < database/schema.sql
```

```bash
/Applications/XAMPP/xamppfiles/bin/mysql -u root < database/seed.sql
```

**2. Tạo file cấu hình**, rồi sửa cổng MySQL trong đó cho đúng máy mình (thường là 3306):

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Trên Windows PowerShell:

```powershell
Copy-Item src/main/resources/db.properties.example src/main/resources/db.properties
```

**3. Build:**

```bash
mvn package
```

**4. Đưa lên Tomcat**, chọn một cách:

- Chép `target/QuanLyDaoTao_JSP.war` vào thư mục `webapps` của Tomcat.
- Hoặc tạo `conf/Catalina/localhost/QuanLyDaoTao_JSP.xml` trỏ tới `target`, sau này chỉ cần build lại:

```xml
<Context docBase="/đường/dẫn/QuanLyDaoTao_JSP/target/QuanLyDaoTao_JSP" reloadable="true" />
```

**5. Mở** `http://localhost:<cổng Tomcat>/QuanLyDaoTao_JSP/`

Theo cấu hình demo trong kế hoạch, Tomcat chạy trên cổng 8081. Dùng `http://localhost:8081/QuanLyDaoTao_JSP/` nếu đã đặt cổng này trong `conf/server.xml`.

## Chạy phần C

Nếu máy đã có CSDL của phần A và B, chạy **một lần** [database/nang-cap-phan-c.sql](database/nang-cap-phan-c.sql) trên CSDL đó để giữ dữ liệu hiện tại. Nếu cài mới, hai tệp schema và seed ở bước 1 đã chứa đầy đủ phần C.

| Tài khoản mẫu | Chức năng mới |
|---|---|
| `gv01` | Vào **Điểm danh**, chọn lớp, ngày và tiết. Đánh dấu sinh viên vắng hoặc vắng có phép rồi lưu. Xem lịch thi của các lớp mình dạy tại **Lịch thi**. |
| `daotao` | Vào **Lớp học → Lịch thi** để xếp hoặc đổi lịch và thông báo cho lớp. Vào **Thống kê** để chọn học kỳ. |
| `sv01` | Vào **Lịch thi** để xem ngày thi và số tiết vắng không phép trên tổng số tiết theo lịch học kỳ, kể cả lớp chưa xếp thi. |
| `admin` | Vào **Nhật ký** để tra thao tác theo tài khoản và ngày. |

Mỗi pull request chạy `mvn verify` với MySQL 8. Bộ kiểm thử khởi động Tomcat riêng và tạo lại CSDL `quanly_daotao_test`. Xem các bước đối chiếu trên giao diện trong [kịch bản demo](docs/KICH_BAN_DEMO.md).

## Khi làm việc

- Sửa code hay JSP xong thì chạy `mvn package`, đợi vài giây rồi tải lại trang.
- Sửa `web.xml` thì lưu lại cả file JSP đang xem, vì Tomcat chỉ biên dịch lại JSP khi chính file đó đổi.
- Không chạy `mvn clean` khi Tomcat đang bật theo cách thứ hai, trang sẽ báo 404. Lỡ chạy thì build lại rồi khởi động lại Tomcat.
- Chạy test, chỉ cần MySQL đang bật. Test tự tạo CSDL riêng `quanly_daotao_test`, không đụng tới `quanly_daotao`:

```bash
mvn verify
```

- Nạp lại dữ liệu mẫu: xoá CSDL `quanly_daotao` trong phpMyAdmin rồi làm lại bước 1.

## Tài khoản mẫu

Mật khẩu ghi trong `database/seed.sql`.

| Tài khoản | Vai trò |
|---|---|
| `admin` | Admin |
| `daotao` | Đào tạo |
| `gv01` đến `gv04` | Giảng viên |
| `sv01` đến `sv10` | Sinh viên |

## Dữ liệu mẫu để thử

| Tình huống | Dùng |
|---|---|
| Lớp còn đúng 1 chỗ | `WEB.262.01` |
| Hai lớp trùng lịch | `WEB.262.01` và `HDH.262.01` |
| Chưa qua học phần trước | `sv06` đăng ký `WEB.262.02` |
| Sinh viên bảo lưu | `sv10` |
| Bằng GPA thang 4, khác thang 10 | đơn học bổng của `sv01`, `sv02` |
| Đơn nghỉ chờ duyệt | `CSDL.261.01`, ngày 19/01/2027 |
| Buổi bù chờ duyệt | `CTDL.261.01`, ngày 23/01/2027 |

## Viết test

| Lớp cha | Có sẵn |
|---|---|
| `CsdlThu` | Nạp lại dữ liệu mẫu trước mỗi test; `giaTri(sql)`, `ghi(sql)`, `loi(...)` |
| `WebThu` | Như trên, thêm web thật; `dangNhap("sv01").mo("/bang-diem")`, `.gui(url, tên, giá trị, ...)` |

## Dùng `Db`

| Hàm | Khi nào |
|---|---|
| `Db.doc(conn -> ...)` | Chỉ đọc |
| `Db.giaoDich(conn -> ...)` | Ghi, không cần trả kết quả |
| `Db.giaoDichTraVe(conn -> ...)` | Ghi và trả kết quả, ví dụ ID vừa tạo |

Ném lỗi bên trong `giaoDich` thì mọi thay đổi trong đó được hoàn tác.
