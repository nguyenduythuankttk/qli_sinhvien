<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Đăng nhập"/></jsp:include>
<form class="bieu-mau hep" method="post" action="${goc}/dang-nhap">
    <label>Tài khoản
        <input name="tenDangNhap" value="<c:out value='${param.tenDangNhap}'/>" autocomplete="username" required autofocus>
    </label>
    <label>Mật khẩu
        <input type="password" name="matKhau" autocomplete="current-password" required>
    </label>
    <button class="nut">Vào</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
