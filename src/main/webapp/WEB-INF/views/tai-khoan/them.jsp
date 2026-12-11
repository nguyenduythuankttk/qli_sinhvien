<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Tài khoản"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/tai-khoan/them">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <label>Tài khoản
        <input name="tenDangNhap" value="<c:out value='${form.tenDangNhap}'/>" required maxlength="20" autocomplete="off">
    </label>
    <label>Vai trò
        <select name="vaiTroId" required>
            <option value="">Chọn</option>
            <c:forEach items="${vaiTro}" var="c">
                <option value="${c.id}" ${c.id.toString() eq form.vaiTroId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
            </c:forEach>
        </select>
    </label>
    <label>Mật khẩu
        <input type="password" name="matKhau" autocomplete="new-password" minlength="6" required>
    </label>
    <button class="nut">Lưu</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
