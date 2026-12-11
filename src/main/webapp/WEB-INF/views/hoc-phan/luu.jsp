<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học phần"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/hoc-phan/${empty hocPhanId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty hocPhanId}"><input type="hidden" name="hocPhanId" value="${hocPhanId}"></c:if>
    <label>Mã
        <input type="text" name="ma" value="<c:out value='${form.ma}'/>" required maxlength="20">
    </label>
    <label>Tên
        <input type="text" name="ten" value="<c:out value='${form.ten}'/>" required maxlength="100">
    </label>
    <label>Tín chỉ
        <input type="number" name="soTinChi" value="<c:out value='${form.soTinChi}'/>" required min="1">
    </label>
    <label>Khoa
        <select name="khoaId" required>
            <option value="">Chọn</option>
            <c:forEach items="${luaChon.khoa}" var="chon">
                <option value="${chon.id}" ${form.khoaId eq chon.id ? 'selected' : ''}><c:out value="${chon.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Học phần trước
        <select name="hocPhanTruocId">
            <option value="">Không có</option>
            <c:forEach items="${luaChon.hocPhanTruoc}" var="chon">
                <c:if test="${chon.id ne hocPhanId}">
                    <option value="${chon.id}" ${form.hocPhanTruocId eq chon.id ? 'selected' : ''}><c:out value="${chon.ten}"/></option>
                </c:if>
            </c:forEach>
        </select>
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty hocPhanId}">
    <form class="xoa" method="post" action="${goc}/hoc-phan/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="hocPhanId" value="${hocPhanId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
