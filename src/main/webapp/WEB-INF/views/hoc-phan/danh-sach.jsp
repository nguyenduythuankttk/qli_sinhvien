<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học phần"/></jsp:include>
<jsp:include page="/WEB-INF/views/chung/thanh-tim.jsp"><jsp:param name="them" value="/hoc-phan/them"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th scope="col">Mã</th><th scope="col">Tên</th><th scope="col">Tín chỉ</th><th scope="col"><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d">
            <tr>
                <td><c:out value="${d.ma}"/></td>
                <td><c:out value="${d.ten}"/></td>
                <td><c:out value="${d.soTinChi}"/></td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/hoc-phan/sua?hocPhanId=${d.id}">Sửa</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
