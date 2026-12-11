<c:if test="${ds.soTrang() gt 1}">
    <nav class="phan-trang" aria-label="Trang">
        <c:forEach begin="1" end="${ds.soTrang()}" var="so">
            <c:url var="toi" value="?"><c:param name="q" value="${param.q}"/><c:param name="trang" value="${so}"/></c:url>
            <a class="nut nut-phu" href="<c:out value='${toi}'/>" ${so eq ds.so ? 'aria-current="page"' : ''}>${so}</a>
        </c:forEach>
    </nav>
</c:if>
