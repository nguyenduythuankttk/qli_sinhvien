<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Đơn học bổng"/></jsp:include>
<p class="phu-de"><c:out value='${hocBong.ten}'/> · <strong>${hocBong.daDuyet}/${hocBong.soSuat}</strong> suất</p>
<div class="cuon">
    <table>
        <thead><tr><th>Hạng</th><th>Sinh viên</th><th>Hệ 4</th><th>Hệ 10</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d" varStatus="stt">
            <tr>
                <td>${stt.count}</td>
                <td><c:out value='${d.hoTen}'/> <small><c:out value='${d.maSv}'/></small></td>
                <td><strong>${d.gpa4}</strong></td>
                <td>${d.gpa10}</td>
                <td class="cuoi"><c:choose>
                    <c:when test="${d.trangThai eq 'DAT'}"><span class="nhan nhan-tot">Đạt</span></c:when>
                    <c:when test="${d.trangThai eq 'KHONG_DAT'}"><span class="nhan nhan-xau">Không đạt</span></c:when>
                    <c:otherwise>
                        <form method="post" action="${goc}/hoc-bong/duyet">
                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="hocBongId" value="${hocBong.id}">
                            <input type="hidden" name="donHocBongId" value="${d.id}">
                            <button class="nut nut-nho nut-xanh" name="ketQua" value="DAT">Duyệt</button>
                            <button class="nut nut-nho nut-do" name="ketQua" value="KHONG_DAT">Từ chối</button>
                        </form>
                    </c:otherwise>
                </c:choose></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
