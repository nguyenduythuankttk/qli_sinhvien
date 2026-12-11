<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Báo nghỉ"/></jsp:include>
<p class="phu-de"><c:out value="${buoi.maLop}"/> · <c:out value="${buoi.hocPhan}"/></p>
<form class="bieu-mau" method="post" action="${goc}/bao-nghi/${empty don ? 'them' : 'gui-lai'}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <c:choose>
        <c:when test="${empty don}"><input type="hidden" name="lichHocId" value="${buoi.lichHocId}"></c:when>
        <c:otherwise><input type="hidden" name="baoNghiId" value="${don.id}"></c:otherwise>
    </c:choose>
    <label>Ngày nghỉ
        <input type="date" name="ngay" value="<c:out value='${form.ngay}'/>" min="${buoi.hocTu}" max="${buoi.hocDen}" required>
    </label>
    <label>Lý do<textarea name="lyDo" maxlength="255" required><c:out value="${form.lyDo}"/></textarea></label>
    <button class="nut">Gửi đơn</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
