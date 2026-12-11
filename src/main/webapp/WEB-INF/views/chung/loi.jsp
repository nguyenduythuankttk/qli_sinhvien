<c:set var="ma" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<c:choose>
    <c:when test="${ma eq 400}"><c:set var="chu" value="Sai yêu cầu"/></c:when>
    <c:when test="${ma eq 403}"><c:set var="chu" value="Không có quyền"/></c:when>
    <c:when test="${ma eq 404}"><c:set var="chu" value="Không tìm thấy"/></c:when>
    <c:otherwise><c:set var="chu" value="Có lỗi"/></c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="${chu}"/></jsp:include>
<p class="ma-loi">${ma}</p>
<a class="nut" href="${goc}/trang-chu">Trang chủ</a>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
