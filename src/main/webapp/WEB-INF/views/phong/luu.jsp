<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Phòng học"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/phong/${empty phongId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty phongId}"><input type="hidden" name="phongId" value="${phongId}"></c:if>
    <label>Mã
        <input type="text" name="ma" value="<c:out value='${form.ma}'/>" required maxlength="20">
    </label>
    <label>Sức chứa
        <input type="number" name="sucChua" value="<c:out value='${form.sucChua}'/>" required min="1">
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty phongId}">
    <form class="xoa" method="post" action="${goc}/phong/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="phongId" value="${phongId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
