<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Trang chủ"/></jsp:include>
<nav class="o-lon" aria-label="Chức năng">
    <c:forEach items="${nguoiDung.menu()}" var="muc">
        <c:if test="${empty muc.con}"><a href="${goc}${muc.url}">${muc.ten}</a></c:if>
        <c:forEach items="${muc.con}" var="con"><a href="${goc}${con.url}">${con.ten}</a></c:forEach>
    </c:forEach>
</nav>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
