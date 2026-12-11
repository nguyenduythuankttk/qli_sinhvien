<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Tài khoản"/></jsp:include>
<dl class="ho-so">
    <dt>Tài khoản</dt><dd><c:out value='${tk.tenDangNhap}'/></dd>
    <c:if test="${not empty tk.ten}"><dt>Họ tên</dt><dd><c:out value='${tk.ten}'/></dd></c:if>
    <dt>Vai trò</dt><dd><c:out value='${tk.vaiTro}'/></dd>
    <dt>Trạng thái</dt><dd><span class="nhan ${tk.hoatDong ? 'nhan-tot' : 'nhan-xau'}">${tk.hoatDong ? 'Mở' : 'Khoá'}</span></dd>
</dl>
<c:if test="${not laMinh and not tk.coHoSo}">
    <form class="bieu-mau" method="post" action="${goc}/tai-khoan/vai-tro">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="taiKhoanId" value="${tk.id}">
        <label>Vai trò
            <select name="vaiTroId" required>
                <c:forEach items="${vaiTro}" var="c">
                    <option value="${c.id}" ${c.id eq tk.vaiTroId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
                </c:forEach>
            </select>
        </label>
        <button class="nut">Lưu</button>
    </form>
</c:if>
<form class="bieu-mau" method="post" action="${goc}/tai-khoan/mat-khau">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="taiKhoanId" value="${tk.id}">
    <label>Mật khẩu mới
        <input type="password" name="matKhau" autocomplete="new-password" minlength="6" required>
    </label>
    <button class="nut">Đặt lại</button>
</form>
<c:if test="${not laMinh}">
    <form class="xoa" method="post" action="${goc}/tai-khoan/trang-thai">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="taiKhoanId" value="${tk.id}">
        <input type="hidden" name="khoa" value="${tk.hoatDong}">
        <button class="nut ${tk.hoatDong ? 'nut-do' : 'nut-xanh'}">${tk.hoatDong ? 'Khoá' : 'Mở'}</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
