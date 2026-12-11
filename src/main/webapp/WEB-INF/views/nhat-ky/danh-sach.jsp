<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Nhật ký"/></jsp:include>
<form method="get" class="thanh">
    <label>Tài khoản<input name="taiKhoan" value="<c:out value='${param.taiKhoan}'/>"></label>
    <label>Ngày<input type="date" name="ngay" value="<c:out value='${param.ngay}'/>"></label>
    <button class="nut">Lọc</button>
</form>
<div class="cuon"><table><thead><tr><th>Thời gian</th><th>Tài khoản</th><th>Thao tác</th><th>Bảng</th><th>Mã</th></tr></thead><tbody>
<c:forEach items="${ds.dong}" var="n"><tr><td><c:out value="${n.luc}"/></td><td><c:out value="${n.taiKhoan}"/></td>
<td><c:out value="${n.hanhDong}"/></td><td><c:out value="${n.tenBang}"/></td><td>${n.doiTuongId}</td></tr></c:forEach>
<c:if test="${empty ds.dong}"><tr><td colspan="5">Trống</td></tr></c:if></tbody></table></div>
<nav class="thanh" aria-label="Phân trang">
<c:forEach items="${['Trước','Sau']}" var="nhan"><c:set var="so" value="${ds.so + (nhan eq 'Trước' ? -1 : 1)}"/>
<c:if test="${so ge 1 and so le ds.soTrang()}"><c:url var="url" value="/nhat-ky"><c:param name="trang" value="${so}"/>
<c:param name="taiKhoan" value="${param.taiKhoan}"/><c:param name="ngay" value="${param.ngay}"/></c:url>
<a class="nut nut-phu" href="<c:out value='${url}'/>">${nhan}</a></c:if></c:forEach>
<span>Trang ${ds.so}/${ds.soTrang()}</span></nav>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
