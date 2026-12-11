<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học kỳ"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/hoc-ky/${empty hocKyId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty hocKyId}"><input type="hidden" name="hocKyId" value="${hocKyId}"></c:if>
    <label>Tên
        <input type="text" name="ten" value="<c:out value='${form.ten}'/>" required maxlength="50">
    </label>
    <label>Bắt đầu
        <input type="date" name="ngayBatDau" value="<c:out value='${form.ngayBatDau}'/>" required>
    </label>
    <label>Kết thúc
        <input type="date" name="ngayKetThuc" value="<c:out value='${form.ngayKetThuc}'/>" required>
    </label>
    <label>Mở đăng ký
        <input type="datetime-local" name="dkMoLuc" value="<c:out value='${form.dkMoLuc}'/>" required step="1">
    </label>
    <label>Đóng đăng ký
        <input type="datetime-local" name="dkDongLuc" value="<c:out value='${form.dkDongLuc}'/>" required step="1">
    </label>
    <label>Tín chỉ tối đa
        <input type="number" name="tinChiToiDa" value="<c:out value='${form.tinChiToiDa}'/>" required min="1">
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty hocKyId}">
    <form class="xoa" method="post" action="${goc}/hoc-ky/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="hocKyId" value="${hocKyId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
