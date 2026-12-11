<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Lớp"/></jsp:include>
<jsp:include page="/WEB-INF/views/chung/thanh-tim.jsp"><jsp:param name="them" value="/lop/them"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Mã</th><th>Tên</th><th>Khoa</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.ma}'/></td>
                <td><c:out value='${d.ten}'/></td>
                <td><c:out value='${d.khoa}'/></td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/lop/sua?lopId=${d.id}">Sửa</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
