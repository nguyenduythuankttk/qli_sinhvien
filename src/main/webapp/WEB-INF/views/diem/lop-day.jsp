<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Nhập điểm"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Lớp</th><th>Học phần</th><th>Học kỳ</th><th>Sĩ số</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.ma}'/></td>
                <td><c:out value='${d.hocPhan}'/></td>
                <td><c:out value='${d.hocKy}'/></td>
                <td>${d.siSo}</td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/nhap-diem/lop?lopHocPhanId=${d.id}">${d.daChot ? 'Xem' : 'Nhập'}</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
