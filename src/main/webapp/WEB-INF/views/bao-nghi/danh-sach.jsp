<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Báo nghỉ"/></jsp:include>
<div class="thanh"><a class="nut" href="${goc}/lich">Chọn buổi</a></div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<c:if test="${not empty ds}">
    <div class="cuon"><table>
        <thead><tr><th>Lớp</th><th>Ngày nghỉ</th><th>Đơn nghỉ</th><th>Buổi bù</th><th>Thao tác</th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="don">
            <tr>
                <td><c:out value="${don.buoi.maLop}"/><br><small><c:out value="${don.lyDo}"/></small></td>
                <td>${don.ngay}</td>
                <td><span class="nhan ${don.trangThai.mau()}">${don.trangThai.ten()}</span></td>
                <td>
                    <c:if test="${not empty don.bu}">
                        ${don.bu.ngay}<br><span class="nhan ${don.bu.trangThai.mau()}">${don.bu.trangThai.ten()}</span>
                    </c:if>
                </td>
                <td class="cuoi">
                    <c:if test="${don.trangThai.choDuyet()}">
                        <form method="post" action="${goc}/bao-nghi/huy">
                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="baoNghiId" value="${don.id}">
                            <button class="nut nut-nho nut-do">Huỷ đơn</button>
                        </form>
                    </c:if>
                    <c:if test="${don.trangThai.guiLai()}">
                        <a class="nut nut-nho" href="${goc}/bao-nghi/gui-lai?baoNghiId=${don.id}">Sửa đơn</a>
                    </c:if>
                    <c:if test="${don.trangThai.daDuyet() and (empty don.bu or don.bu.trangThai.guiLai())}">
                        <a class="nut nut-nho" href="${goc}/bao-nghi/day-bu?baoNghiId=${don.id}">Dạy bù</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
