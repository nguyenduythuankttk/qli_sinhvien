<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="${suaDuoc ? 'Sinh viên' : 'Hồ sơ'}"/></jsp:include>
<dl class="ho-so">
    <dt>Mã</dt><dd><c:out value='${sv.maSv}'/></dd>
    <dt>Họ tên</dt><dd><c:out value='${sv.hoTen}'/></dd>
    <dt>Ngày sinh</dt><dd>${sv.ngaySinhHien()}</dd>
    <dt>Giới tính</dt><dd>${sv.gioiTinhHien()}</dd>
    <dt>Lớp</dt><dd><c:out value='${sv.lop}'/></dd>
    <dt>Email</dt><dd><c:out value='${sv.email}'/></dd>
    <dt>Điện thoại</dt><dd><c:out value='${sv.sdt}'/></dd>
    <dt>Tài khoản</dt><dd><c:out value='${sv.taiKhoan}'/></dd>
    <dt>Trạng thái</dt><dd><span class="nhan ${sv.dangHoc() ? 'nhan-tot' : ''}">${sv.trangThaiHien()}</span></dd>
</dl>
<c:if test="${suaDuoc}"><a class="nut" href="${goc}/sinh-vien/sua?sinhVienId=${sv.id}">Sửa</a></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
