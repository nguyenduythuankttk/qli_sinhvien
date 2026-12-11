<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Mật khẩu"/></jsp:include>
<form class="bieu-mau hep" method="post" action="${goc}/doi-mat-khau">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <label>Cũ
        <input type="password" name="matKhauCu" autocomplete="current-password" required>
    </label>
    <label>Mới
        <input type="password" name="matKhauMoi" autocomplete="new-password" minlength="6" required>
    </label>
    <label>Nhập lại
        <input type="password" name="nhapLai" autocomplete="new-password" minlength="6" required>
    </label>
    <button class="nut">Lưu</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
