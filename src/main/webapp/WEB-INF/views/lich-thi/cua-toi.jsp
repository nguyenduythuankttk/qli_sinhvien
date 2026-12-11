<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Lịch thi"/></jsp:include>
<div class="cuon"><table><thead><tr><th>Học phần</th><th>Ngày</th><th>Tiết</th><th>Phòng</th>
<c:if test="${(not empty ds and ds[0].vang ne null) or nguoiDung.vaiTro eq 'Sinh viên'}"><th>Vắng</th></c:if></tr></thead><tbody>
<c:forEach items="${ds}" var="l"><tr>
    <td><c:out value="${l.hocPhan}"/><br><small><c:out value="${l.ma}"/></small></td>
    <td><c:out value="${l.ngay}" default="Chưa xếp"/></td>
    <td><c:if test="${not empty l.ngay}">${l.tietBatDau}–${l.tietKetThuc}</c:if></td>
    <td><c:out value="${l.phong}"/></td><c:if test="${l.vang ne null}">
    <td>${l.vang}/${l.tongTiet} tiết <c:if test="${l.camThi()}"><span class="nhan nhan-xau">Cấm thi</span></c:if></td></c:if>
</tr></c:forEach>
<c:if test="${empty ds}"><tr><td colspan="4">Trống</td></tr></c:if></tbody></table></div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
