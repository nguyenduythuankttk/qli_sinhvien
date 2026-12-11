<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Lớp học phần"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/lop-hoc-phan/${empty lopHocPhanId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty lopHocPhanId}"><input type="hidden" name="lopHocPhanId" value="${lopHocPhanId}"></c:if>
    <label>Mã lớp<input name="ma" value="<c:out value='${form.ma}'/>" maxlength="30" required></label>
    <label>Học phần
        <select name="hocPhanId" required>
            <option value="">Chọn</option>
            <c:forEach items="${luaChon.hocPhan}" var="chon">
                <option value="${chon.id}" ${form.hocPhanId eq chon.id ? 'selected' : ''}><c:out value="${chon.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Học kỳ
        <select name="hocKyId" required>
            <option value="">Chọn</option>
            <c:forEach items="${luaChon.hocKy}" var="chon">
                <option value="${chon.id}" ${form.hocKyId eq chon.id ? 'selected' : ''}><c:out value="${chon.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Giảng viên
        <select name="giangVienId" required>
            <option value="">Chọn</option>
            <c:forEach items="${luaChon.giangVien}" var="chon">
                <option value="${chon.id}" ${form.giangVienId eq chon.id ? 'selected' : ''}><c:out value="${chon.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Sĩ số<input type="number" name="siSoToiDa" min="1" value="<c:out value='${form.siSoToiDa}'/>" required></label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty lopHocPhanId}">
    <form class="xoa" method="post" action="${goc}/lop-hoc-phan/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="lopHocPhanId" value="${lopHocPhanId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
