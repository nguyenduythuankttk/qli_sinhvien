<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Tài khoản"/></jsp:include>
<jsp:include page="/WEB-INF/views/chung/thanh-tim.jsp"><jsp:param name="them" value="/tai-khoan/them"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Tài khoản</th><th>Họ tên</th><th>Vai trò</th><th>Trạng thái</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds.dong}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.tenDangNhap}'/></td>
                <td><c:out value='${d.ten}'/></td>
                <td><c:out value='${d.vaiTro}'/></td>
                <td><span class="nhan ${d.hoatDong ? 'nhan-tot' : 'nhan-xau'}">${d.hoatDong ? 'Mở' : 'Khoá'}</span></td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/tai-khoan/sua?taiKhoanId=${d.id}">Sửa</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds.dong}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/phan-trang.jsp"/>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
