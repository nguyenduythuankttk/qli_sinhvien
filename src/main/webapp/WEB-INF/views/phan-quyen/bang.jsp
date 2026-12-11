<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Phân quyền"/></jsp:include>
<c:forEach items="${vaiTro}" var="v">
    <form id="vai-tro-${v.id}" method="post" action="${goc}/phan-quyen">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="vaiTroId" value="${v.id}">
    </form>
</c:forEach>
<div class="cuon">
    <table class="bang-quyen">
        <thead><tr><th>Quyền</th><c:forEach items="${vaiTro}" var="v"><th><c:out value='${v.ten}'/></th></c:forEach></tr></thead>
        <tbody>
        <c:forEach items="${quyen}" var="q">
            <tr>
                <th scope="row"><c:out value='${q.ten}'/></th>
                <c:forEach items="${vaiTro}" var="v">
                    <td>
                        <c:if test="${v.batBuoc(q)}"><input type="hidden" name="quyenId" value="${q.id}" form="vai-tro-${v.id}"></c:if>
                        <input type="checkbox" name="quyenId" value="${q.id}" form="vai-tro-${v.id}"
                               aria-label="<c:out value='${v.ten}'/>: <c:out value='${q.ten}'/>"
                               ${v.co(q) ? 'checked' : ''} ${v.batBuoc(q) ? 'disabled' : ''}>
                    </td>
                </c:forEach>
            </tr>
        </c:forEach>
        </tbody>
        <tfoot><tr><th><span class="an">Lưu</span></th>
            <c:forEach items="${vaiTro}" var="v"><td><button class="nut nut-nho" form="vai-tro-${v.id}" aria-label="Lưu <c:out value='${v.ten}'/>">Lưu</button></td></c:forEach>
        </tr></tfoot>
    </table>
</div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
