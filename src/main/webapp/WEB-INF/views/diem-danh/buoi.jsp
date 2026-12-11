<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Điểm danh"/></jsp:include>
<h2><c:out value="${ds.lop.ma}"/> · <c:out value="${ds.lop.hocPhan}"/></h2>
<form method="get" class="thanh">
    <input type="hidden" name="lopHocPhanId" value="${ds.lop.id}">
    <label>Ngày học<input type="date" name="ngay" value="${ds.ngay}" max="${homNay}" required></label>
    <button class="nut">Xem</button>
</form>
<nav class="thanh" aria-label="Buổi học">
<c:forEach items="${ds.cacTiet}" var="t">
    <a class="nut nut-phu" href="?lopHocPhanId=${ds.lop.id}&amp;ngay=${ds.ngay}&amp;tietBatDau=${t.batDau}">Tiết ${t.batDau}–${t.ketThuc}</a>
</c:forEach></nav>
<c:choose><c:when test="${empty ds.tiet}"><p class="trong">Không có buổi học</p></c:when>
<c:otherwise>
<h2>Tiết ${ds.tiet.batDau}–${ds.tiet.ketThuc}</h2>
<c:set var="khoa" value="${ds.lop.daChot or ds.ngay.isAfter(homNay)}"/>
<form method="post" action="${goc}/diem-danh/buoi?lopHocPhanId=${ds.lop.id}&amp;ngay=${ds.ngay}&amp;tietBatDau=${ds.tiet.batDau}">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <div class="cuon"><table><thead><tr><th>Mã SV</th><th>Họ tên</th><th>Vắng</th><th>Có phép</th></tr></thead><tbody>
    <c:forEach items="${ds.sinhVien}" var="sv"><tr><td><c:out value="${sv.ma}"/></td><td><c:out value="${sv.ten}"/></td>
        <td><input aria-label="Vắng <c:out value='${sv.ma}'/>" type="checkbox" name="vang" value="${sv.dangKyId}" ${sv.trangThai eq 'VANG' ? 'checked' : ''} ${khoa ? 'disabled' : ''}></td>
        <td><input aria-label="Có phép <c:out value='${sv.ma}'/>" type="checkbox" name="coPhep" value="${sv.dangKyId}" ${sv.trangThai eq 'CO_PHEP' ? 'checked' : ''} ${khoa ? 'disabled' : ''}></td>
    </tr></c:forEach></tbody></table></div>
    <c:if test="${not khoa and not empty ds.sinhVien}"><button class="nut">Lưu</button></c:if>
    <c:if test="${ds.lop.daChot}"><p class="nhan">Đã chốt điểm</p></c:if>
</form></c:otherwise></c:choose>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
