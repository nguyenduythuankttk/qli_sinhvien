# Kịch bản demo quản lý đào tạo

Dùng cơ sở dữ liệu mẫu trên máy demo. Đăng nhập bằng các tài khoản trong README và mở các vai trò ở các hồ sơ trình duyệt riêng để giữ phiên.

| Thời lượng | Vai trò | Thao tác và kết quả |
|---|---|---|
| 1 phút | Admin | Mở **Phân quyền**. Đăng nhập cùng lúc bằng tài khoản sinh viên, tắt quyền học bổng của vai trò Sinh viên rồi tải lại trang học bổng. Trang trả về 403. Bật lại quyền trước phần học bổng. |
| 2 phút | Đào tạo | Mở **Danh mục**, tìm học phần WEB và phòng A101. Trong **Mở lớp**, mở lịch lớp WEB.262.01 để đối chiếu phòng và tiết học. Khi demo thêm lớp, thử xếp cùng phòng hoặc cùng giảng viên vào tiết đang có lớp. Hệ thống báo trùng lịch. |
| 2 phút | Sinh viên | Mở **Đăng ký** ở học kỳ HK2 2026–2027. Dùng `sv01` và `sv02` đăng ký lớp WEB.262.01 còn một chỗ. Một người chọn được. Người còn lại thấy lớp hết chỗ khi tải lại hoặc nhận lỗi nếu gửi cùng lúc. Người đăng ký được kiểm tra lớp trong lịch tuần bắt đầu 22/02/2027. |
| 3 phút | Giảng viên, Đào tạo, Sinh viên | Giảng viên báo nghỉ từ lịch tuần. Đào tạo mở **Duyệt nghỉ** và duyệt. Sinh viên của lớp thấy nhãn **Nghỉ** và thông báo. Giảng viên đề xuất buổi bù, Đào tạo kiểm tra số sinh viên trùng lịch và duyệt. Sinh viên mở thông báo mới để đến đúng tuần và đánh dấu đã đọc. |
| 2 phút | Giảng viên, Sinh viên, Đào tạo | `gv01` mở bảng điểm của CTDL.261.01. Nhập quá trình 8.0, thi 8.8 cho một sinh viên rồi điền điểm các dòng còn lại và chốt. Sinh viên xem điểm 8.5, chữ A. Đào tạo mở danh sách đơn học bổng để đối chiếu thứ hạng và số suất. |

## Chuẩn bị dữ liệu

- Đăng ký tín chỉ. Nếu thời gian đăng ký của dữ liệu mẫu đã đóng, Đào tạo mở lại khoảng đăng ký trong **Danh mục → Học kỳ**. Lớp WEB.262.01 cần còn đúng một chỗ.
- Báo nghỉ. Chọn buổi thuộc học kỳ chưa kết thúc và có ngày nghỉ sau hôm nay. Với dữ liệu mẫu trước ngày 18/01/2027, có thể dùng buổi thứ Hai của CTDL.261.01. Nếu chọn dữ liệu khác, dùng một lớp có sinh viên đã đăng ký để hiển thị thông báo cho đúng người nhận.
- Dạy bù. Chọn ngày sau ngày nghỉ và trong cùng học kỳ. Thử một phòng đang có lớp trước, sau đó chọn phòng trống. Đối chiếu ngày và tiết trên lịch của sinh viên.
- Bảng điểm. Chốt điểm là thao tác một lần. Dùng lại dữ liệu mẫu trên máy demo nếu cần diễn tập tiếp.

## Đối chiếu kiểm thử chéo

| Tình huống trong kế hoạch | Bài kiểm thử |
|---|---|
| 1–3, 7–9 | `PhanQuyenWebIT` và `ChucNangWebIT` |
| 4, 6, 13–14 | `DaoTaoPhanBWebIT` |
| 5, 15–17 | `ChucNangWebIT` và `QuyDoiDiemTest` |
| 10–11 | `DangKyIT` |
| 12, 18 | `HocBongIT` và `HocBongTest` |

Chạy `mvn verify` với thông tin kết nối MySQL trong `db.properties`. Bộ kiểm thử tạo lại cơ sở dữ liệu `quanly_daotao_test` để kiểm tra độc lập.
