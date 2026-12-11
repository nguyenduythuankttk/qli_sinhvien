<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Mở lớp"/></jsp:include>
<jsp:include page="/WEB-INF/views/chung/thanh-tim.jsp"><jsp:param name="them" value="/lop-hoc-phan/them"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Mã lớp</th><th>Học phần</th><th>Học kỳ</th><th>Giảng viên</th><th>Thao tác</th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="lop">
            <tr>
                <td><c:out value="${lop.ma}"/></td>
                <td><c:out value="${lop.hocPhan}"/></td>
                <td><c:out value="${lop.hocKy}"/></td>
                <td><c:out value="${lop.giangVien}"/></td>
                <td class="cuoi">
                    <a class="nut nut-nho nut-phu" href="${goc}/lop-hoc-phan/lich?lopHocPhanId=${lop.id}">Lịch</a>
                    <a class="nut nut-nho" href="${goc}/lop-hoc-phan/sua?lopHocPhanId=${lop.id}">Sửa</a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
