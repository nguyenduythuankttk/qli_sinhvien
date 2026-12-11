<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Giảng viên"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/giang-vien/${empty giangVienId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty giangVienId}"><input type="hidden" name="giangVienId" value="${giangVienId}"></c:if>
    <label>Mã
        <input name="maGv" value="<c:out value='${form.maGv}'/>" required maxlength="20">
    </label>
    <label>Họ tên
        <input name="hoTen" value="<c:out value='${form.hoTen}'/>" required maxlength="100">
    </label>
    <label>Email
        <input type="email" name="email" value="<c:out value='${form.email}'/>">
    </label>
    <label>Khoa
        <select name="khoaId" required>
            <option value="">Chọn</option>
            <c:forEach items="${khoa}" var="c">
                <option value="${c.id}" ${c.id.toString() eq form.khoaId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
            </c:forEach>
        </select>
    </label>
    <c:if test="${empty giangVienId}">
    <label>Mật khẩu
        <input type="password" name="matKhau" autocomplete="new-password" minlength="6" required>
    </label>
    </c:if>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty giangVienId}">
    <form class="xoa" method="post" action="${goc}/giang-vien/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="giangVienId" value="${giangVienId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
