<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Sinh viên"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/sinh-vien/${empty sinhVienId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty sinhVienId}"><input type="hidden" name="sinhVienId" value="${sinhVienId}"></c:if>
    <label>Mã
        <input name="maSv" value="<c:out value='${form.maSv}'/>" required maxlength="20">
    </label>
    <label>Họ tên
        <input name="hoTen" value="<c:out value='${form.hoTen}'/>" required maxlength="100">
    </label>
    <label>Ngày sinh
        <input type="date" name="ngaySinh" value="<c:out value='${form.ngaySinh}'/>" required>
    </label>
    <label>Giới tính
        <select name="gioiTinh" required>
            <option value="NAM" ${form.gioiTinh eq 'NAM' ? 'selected' : ''}>Nam</option>
            <option value="NU" ${form.gioiTinh eq 'NU' ? 'selected' : ''}>Nữ</option>
            <option value="KHAC" ${form.gioiTinh eq 'KHAC' ? 'selected' : ''}>Khác</option>
        </select>
    </label>
    <label>Email
        <input type="email" name="email" value="<c:out value='${form.email}'/>">
    </label>
    <label>Điện thoại
        <input type="tel" name="sdt" value="<c:out value='${form.sdt}'/>">
    </label>
    <label>Lớp
        <select name="lopId" required>
            <option value="">Chọn</option>
            <c:forEach items="${lop}" var="c">
                <option value="${c.id}" ${c.id.toString() eq form.lopId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
            </c:forEach>
        </select>
    </label>
    <label>Trạng thái
        <select name="trangThai" required>
            <option value="DANG_HOC" ${form.trangThai eq 'DANG_HOC' ? 'selected' : ''}>Đang học</option>
            <option value="BAO_LUU" ${form.trangThai eq 'BAO_LUU' ? 'selected' : ''}>Bảo lưu</option>
            <option value="THOI_HOC" ${form.trangThai eq 'THOI_HOC' ? 'selected' : ''}>Thôi học</option>
            <option value="TOT_NGHIEP" ${form.trangThai eq 'TOT_NGHIEP' ? 'selected' : ''}>Tốt nghiệp</option>
        </select>
    </label>
    <c:if test="${empty sinhVienId}">
    <label>Mật khẩu
        <input type="password" name="matKhau" autocomplete="new-password" minlength="6" required>
    </label>
    </c:if>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty sinhVienId}">
    <form class="xoa" method="post" action="${goc}/sinh-vien/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="sinhVienId" value="${sinhVienId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
