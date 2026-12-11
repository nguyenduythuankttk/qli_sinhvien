<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Duyệt nghỉ"/></jsp:include>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<c:if test="${not empty ds}">
    <div class="cuon"><table>
        <thead><tr><th>Lớp</th><th>Giảng viên</th><th>Ngày</th><th>Loại đơn</th><th>Thao tác</th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="don">
            <tr>
                <td><c:out value="${don.buoi.maLop}"/></td>
                <td><c:out value="${don.buoi.giangVien}"/></td>
                <td>${don.trangThai.choDuyet() ? don.ngay : don.bu.ngay}</td>
                <td>${don.trangThai.choDuyet() ? 'Báo nghỉ' : 'Dạy bù'}</td>
                <td class="cuoi"><a class="nut nut-nho" href="${goc}/duyet-nghi/chi-tiet?baoNghiId=${don.id}">Xem</a></td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
