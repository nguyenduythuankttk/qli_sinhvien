<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Lớp"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/lop/${empty lopId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty lopId}"><input type="hidden" name="lopId" value="${lopId}"></c:if>
    <label>Mã
        <input name="ma" value="<c:out value='${form.ma}'/>" required maxlength="20">
    </label>
    <label>Tên
        <input name="ten" value="<c:out value='${form.ten}'/>" required maxlength="100">
    </label>
    <label>Khoa
        <select name="khoaId" required>
            <option value="">Chọn</option>
            <c:forEach items="${khoa}" var="c">
                <option value="${c.id}" ${c.id.toString() eq form.khoaId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
            </c:forEach>
        </select>
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty lopId}">
    <form class="xoa" method="post" action="${goc}/lop/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="lopId" value="${lopId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
