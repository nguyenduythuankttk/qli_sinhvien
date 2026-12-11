<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Học bổng"/></jsp:include>
<div class="cuon">
    <table>
        <thead><tr><th>Tên</th><th>Tiền</th><th>GPA</th><th>Hạn</th><th><span class="an">Thao tác</span></th></tr></thead>
        <tbody>
        <c:forEach items="${ds}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.hocBong.ten}'/></td>
                <td class="so">${d.hocBong.tienHien()}</td>
                <td>${d.hocBong.gpa4ToiThieu}</td>
                <td class="so">${d.hocBong.hanHien()}</td>
                <td class="cuoi"><c:choose>
                    <c:when test="${d.trangThai eq 'DAT'}"><span class="nhan nhan-tot">Đạt</span></c:when>
                    <c:when test="${d.trangThai eq 'KHONG_DAT'}"><span class="nhan nhan-xau">Không đạt</span></c:when>
                    <c:when test="${d.trangThai eq 'CHO_DUYET'}"><span class="nhan">Chờ</span></c:when>
                    <c:when test="${d.nopDuoc()}">
                        <form method="post" action="${goc}/xin-hoc-bong/nop">
                            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                            <input type="hidden" name="hocBongId" value="${d.hocBong.id}">
                            <button class="nut nut-nho">Nộp</button>
                        </form>
                    </c:when>
                    <c:otherwise><span class="nhan">${d.lyDo}</span></c:otherwise>
                </c:choose></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
