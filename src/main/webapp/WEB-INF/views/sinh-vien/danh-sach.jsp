<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Sinh viên"/></jsp:include>
<jsp:include page="/WEB-INF/views/chung/thanh-tim.jsp"><jsp:param name="them" value="/sinh-vien/them"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Mã</th><th>Họ tên</th><th>Lớp</th><th>Trạng thái</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds.dong}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.maSv}'/></td>
                <td><c:out value='${d.hoTen}'/></td>
                <td><c:out value='${d.lop}'/></td>
                <td><span class="nhan ${d.dangHoc() ? 'nhan-tot' : ''}">${d.trangThaiHien()}</span></td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/sinh-vien/chi-tiet?sinhVienId=${d.id}">Xem</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds.dong}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/phan-trang.jsp"/>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
