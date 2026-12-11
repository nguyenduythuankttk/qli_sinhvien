<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Xét đơn"/></jsp:include>
<c:set var="don" value="${xem.don}"/>
<dl class="ho-so">
    <dt>Lớp</dt><dd><c:out value="${don.buoi.maLop}"/> · <c:out value="${don.buoi.hocPhan}"/></dd>
    <dt>Giảng viên</dt><dd><c:out value="${don.buoi.giangVien}"/></dd>
    <dt>Ngày nghỉ</dt><dd>${don.ngay} · <span class="nhan ${don.trangThai.mau()}">${don.trangThai.ten()}</span></dd>
    <dt>Lý do</dt><dd><c:out value="${don.lyDo}"/></dd>
    <c:if test="${not empty don.bu}">
        <dt>Ngày bù</dt><dd>${don.bu.ngay} · <span class="nhan ${don.bu.trangThai.mau()}">${don.bu.trangThai.ten()}</span></dd>
        <dt>Phòng</dt><dd><c:out value="${don.bu.phong}"/></dd>
        <dt>Tiết</dt><dd>${don.bu.tiet.batDau}–${don.bu.tiet.ketThuc}</dd>
        <c:if test="${don.bu.trangThai.choDuyet()}">
            <dt>Sinh viên trùng</dt><dd>${xem.sinhVienTrung}</dd>
        </c:if>
    </c:if>
</dl>
<c:if test="${don.trangThai.choDuyet()}">
    <form class="hanh-dong" method="post" action="${goc}/duyet-nghi/nghi">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="baoNghiId" value="${don.id}">
        <button class="nut nut-xanh" name="quyetDinh" value="duyet">Duyệt</button>
        <button class="nut nut-do" name="quyetDinh" value="tu-choi">Từ chối</button>
    </form>
</c:if>
<c:if test="${not empty don.bu and don.bu.trangThai.choDuyet()}">
    <c:if test="${xem.trungTaiNguyen}"><p class="bao bao-loi" role="alert">Trùng lịch phòng hoặc giảng viên</p></c:if>
    <form method="post" action="${goc}/duyet-nghi/day-bu">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="baoNghiId" value="${don.id}">
        <input type="hidden" name="dayBuId" value="${don.bu.id}">
        <c:if test="${xem.sinhVienTrung gt 0 and not xem.trungTaiNguyen}">
            <p><label><input type="checkbox" name="chapNhanTrung" value="co"> Chấp nhận sinh viên trùng lịch</label></p>
        </c:if>
        <div class="hanh-dong">
            <c:if test="${not xem.trungTaiNguyen}"><button class="nut nut-xanh" name="quyetDinh" value="duyet">Duyệt</button></c:if>
            <button class="nut nut-do" name="quyetDinh" value="tu-choi">Từ chối</button>
        </div>
    </form>
</c:if>
<a class="nut nut-phu" href="${goc}/duyet-nghi">Quay lại</a>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
