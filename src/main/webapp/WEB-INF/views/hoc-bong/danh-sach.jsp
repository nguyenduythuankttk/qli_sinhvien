<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học bổng"/></jsp:include>
<div class="thanh"><a class="nut" href="${goc}/hoc-bong/them">Thêm</a></div>
<div class="cuon">
    <table>
        <thead><tr><th>Tên</th><th>Học kỳ</th><th>Suất</th><th>Hạn</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.ten}'/></td>
                <td><c:out value='${d.hocKy}'/></td>
                <td>${d.daDuyet}/${d.soSuat}</td>
                <td class="so">${d.hanHien()}</td>
                <td class="cuoi">
                    <a class="nut nut-nho" href="${goc}/hoc-bong/don?hocBongId=${d.id}">Đơn ${d.soDon}</a>
                    <a class="nut nut-nho nut-phu" href="${goc}/hoc-bong/sua?hocBongId=${d.id}">Sửa</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
