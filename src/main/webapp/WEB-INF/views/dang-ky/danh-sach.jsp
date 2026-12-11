<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Đăng ký tín chỉ"/></jsp:include>
<c:if test="${not empty trang.ky}">
    <div class="thanh">
        <form class="tim" method="get" action="${goc}/dang-ky">
            <label class="an" for="hoc-ky">Học kỳ</label>
            <select id="hoc-ky" name="hocKyId">
                <c:forEach items="${trang.cacKy}" var="ky">
                    <option value="${ky.id}" ${ky.id eq trang.ky.id ? 'selected' : ''}><c:out value="${ky.ten}"/></option>
                </c:forEach>
            </select>
            <button class="nut nut-nho">Xem</button>
        </form>
        <strong>${trang.tinChi} / ${trang.ky.tinChiToiDa} TC</strong>
    </div>
    <p><span class="nhan ${trang.mo ? 'nhan-tot' : ''}">${trang.mo ? 'Đang mở' : 'Đã đóng'}</span></p>
    <div class="cuon dang-ky">
        <table role="table">
            <thead><tr><th>Mã lớp</th><th>Học phần</th><th>Lịch</th><th>Chỗ</th><th>Thao tác</th></tr></thead>
            <tbody role="rowgroup">
            <c:forEach items="${trang.lop}" var="lop">
                <tr role="row">
                    <td role="cell" class="dk-ma"><c:out value="${lop.ma}"/></td>
                    <td role="cell" class="dk-mon"><c:out value="${lop.ten}"/><br><small>${lop.tinChi} TC</small></td>
                    <td role="cell" class="dk-lich">
                        <c:forEach items="${trang.lich[lop.lopHocPhanId]}" var="lich">
                            <span class="so">${lich.thu eq 8 ? 'CN' : 'T'}<c:if test="${lich.thu ne 8}">${lich.thu}</c:if>
                                · tiết ${lich.tiet.batDau}–${lich.tiet.ketThuc} · <c:out value="${lich.phong}"/></span><br>
                        </c:forEach>
                    </td>
                    <td role="cell" class="dk-cho">${lop.conCho}<span class="dk-don-vi"> chỗ</span></td>
                    <td role="cell" class="cuoi dk-chon">
                        <c:choose>
                            <c:when test="${not empty lop.dangKyId}">
                                <span class="nhan nhan-tot">Đã chọn</span>
                                <c:if test="${trang.mo and not lop.coDiem}">
                                    <form method="post" action="${goc}/dang-ky/huy">
                                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                        <input type="hidden" name="hocKyId" value="${trang.ky.id}">
                                        <input type="hidden" name="dangKyId" value="${lop.dangKyId}">
                                        <button class="nut nut-nho nut-do">Huỷ</button>
                                    </form>
                                </c:if>
                            </c:when>
                            <c:when test="${trang.mo and lop.conCho gt 0}">
                                <form method="post" action="${goc}/dang-ky/them">
                                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                    <input type="hidden" name="hocKyId" value="${trang.ky.id}">
                                    <input type="hidden" name="lopHocPhanId" value="${lop.lopHocPhanId}">
                                    <button class="nut nut-nho">Đăng ký</button>
                                </form>
                            </c:when>
                            <c:when test="${lop.conCho eq 0}"><span class="nhan">Hết chỗ</span></c:when>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</c:if>
<c:if test="${empty trang.lop}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
