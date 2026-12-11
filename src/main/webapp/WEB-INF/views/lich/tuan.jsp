<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Lịch tuần"/></jsp:include>
<nav class="thanh" aria-label="Chọn tuần">
    <a class="nut nut-nho nut-phu" href="${goc}/lich?ngay=${lich.tuanTruoc}">Tuần trước</a>
    <strong>${lich.batDau} – ${lich.ketThuc}</strong>
    <a class="nut nut-nho nut-phu" href="${goc}/lich?ngay=${lich.tuanSau}">Tuần sau</a>
</nav>
<form class="thanh" method="get" action="${goc}/lich">
    <label>Đến ngày<input type="date" name="ngay" value="${lich.batDau}" required></label>
    <button class="nut nut-nho">Xem</button>
</form>
<c:forEach items="${lich.ngay}" var="ngay" varStatus="viTri">
    <section class="hoc-ky">
        <h2><c:choose><c:when test="${viTri.last}">Chủ nhật</c:when><c:otherwise>Thứ ${viTri.index + 2}</c:otherwise></c:choose> · ${ngay.ngay}</h2>
        <c:choose>
            <c:when test="${empty ngay.buoi}"><p class="trong">Trống</p></c:when>
            <c:otherwise>
                <div class="cuon"><table>
                    <thead><tr><th>Lớp</th><th>Tiết</th><th>Phòng</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                    <tbody>
                    <c:forEach items="${ngay.buoi}" var="buoi">
                        <tr>
                            <td><c:out value="${buoi.maLop}"/><br><small><c:out value="${buoi.hocPhan}"/></small></td>
                            <td>${buoi.tiet.batDau}–${buoi.tiet.ketThuc}</td>
                            <td><c:out value="${buoi.phong}"/></td>
                            <td>
                                <c:if test="${buoi.nghi}"><span class="nhan nhan-xau">Nghỉ</span></c:if>
                                <c:if test="${buoi.bu}"><span class="nhan nhan-tot">Học bù</span></c:if>
                                <c:if test="${not buoi.nghi and not buoi.bu}"><span class="nhan">Lịch học</span></c:if>
                            </td>
                            <td class="cuoi">
                                <c:if test="${nguoiDung.coTheBaoNghi() and buoi.cuaGiangVien and not buoi.bu and not buoi.nghi}">
                                    <a class="nut nut-nho nut-phu" href="${goc}/bao-nghi/them?lichHocId=${buoi.lichHocId}&amp;ngay=${buoi.ngay}">Báo nghỉ</a>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table></div>
            </c:otherwise>
        </c:choose>
    </section>
</c:forEach>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
