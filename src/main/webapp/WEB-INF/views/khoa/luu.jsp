<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Khoa"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/khoa/${empty khoaId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty khoaId}"><input type="hidden" name="khoaId" value="${khoaId}"></c:if>
    <label>Mã
        <input name="ma" value="<c:out value='${form.ma}'/>" required maxlength="20">
    </label>
    <label>Tên
        <input name="ten" value="<c:out value='${form.ten}'/>" required maxlength="100">
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty khoaId}">
    <form class="xoa" method="post" action="${goc}/khoa/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="khoaId" value="${khoaId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
