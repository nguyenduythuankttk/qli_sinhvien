<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học bổng"/></jsp:include>
<form class="bieu-mau" method="post" action="${goc}/hoc-bong/${empty hocBongId ? 'them' : 'sua'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:if test="${not empty hocBongId}"><input type="hidden" name="hocBongId" value="${hocBongId}"></c:if>
    <label>Tên
        <input name="ten" value="<c:out value='${form.ten}'/>" required maxlength="100">
    </label>
    <label>Học kỳ
        <select name="hocKyId" required>
            <option value="">Chọn</option>
            <c:forEach items="${hocKy}" var="c">
                <option value="${c.id}" ${c.id.toString() eq form.hocKyId ? 'selected' : ''}><c:out value='${c.ten}'/></option>
            </c:forEach>
        </select>
    </label>
    <label>Số tiền
        <input type="number" name="soTien" value="<c:out value='${form.soTien}'/>" required min="1" step="1">
    </label>
    <label>Số suất
        <input type="number" name="soSuat" value="<c:out value='${form.soSuat}'/>" required min="1" step="1">
    </label>
    <label>GPA hệ 4
        <input type="number" name="gpa4ToiThieu" value="<c:out value='${form.gpa4ToiThieu}'/>" required min="0" max="4" step="0.01">
    </label>
    <label>Tín chỉ
        <input type="number" name="tinChiToiThieu" value="<c:out value='${form.tinChiToiThieu}'/>" required min="0" step="1">
    </label>
    <label>Hạn nộp
        <input type="date" name="hanNop" value="<c:out value='${form.hanNop}'/>" required>
    </label>
    <button class="nut">Lưu</button>
</form>
<c:if test="${not empty hocBongId}">
    <form class="xoa" method="post" action="${goc}/hoc-bong/xoa" onsubmit="return confirm('Xoá?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="hocBongId" value="${hocBongId}">
        <button class="nut nut-do">Xoá</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
