<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Nhập điểm"/></jsp:include>
<p class="phu-de"><c:out value='${bang.lop.ma}'/> · <c:out value='${bang.lop.hocPhan}'/>
    <c:if test="${bang.lop.daChot}"><span class="nhan nhan-tot">Đã chốt</span></c:if></p>
<form method="post" action="${goc}/nhap-diem/lop">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="lopHocPhanId" value="${bang.lop.id}">
<div class="cuon">
    <table>
        <thead><tr><th>Mã</th><th>Họ tên</th><th>QT</th><th>Thi</th><th>Tổng</th></tr></thead>
        <tbody>
        <c:forEach items="${bang.dong}" var="d" varStatus="stt">
            <tr>
                <td><input type="hidden" name="dangKyId" value="${d.dangKyId}"><c:out value='${d.maSv}'/></td>
                <td><c:out value='${d.hoTen}'/></td>
                <td><c:choose>
                    <c:when test="${bang.lop.daChot}">${d.diemQt}</c:when>
                    <c:otherwise><input class="o-diem" type="number" name="diemQt" min="0" max="10" step="0.1" aria-label="Quá trình <c:out value='${d.hoTen}'/>"
                        value="<c:out value='${empty nhap ? d.diemQt : nhap[d.dangKyId].qt}'/>"></c:otherwise>
                </c:choose></td>
                <td><c:choose>
                    <c:when test="${bang.lop.daChot}">${d.diemThi}</c:when>
                    <c:otherwise><input class="o-diem" type="number" name="diemThi" min="0" max="10" step="0.1" aria-label="Thi <c:out value='${d.hoTen}'/>"
                        value="<c:out value='${empty nhap ? d.diemThi : nhap[d.dangKyId].thi}'/>"></c:otherwise>
                </c:choose></td>
                <td><strong>${d.tong()}</strong></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty bang.dong}"><p class="trong">Trống</p></c:if>
    <c:if test="${not bang.lop.daChot}"><button class="nut">Lưu</button></c:if>
</form>
<c:if test="${not bang.lop.daChot}">
    <form class="xoa" method="post" action="${goc}/nhap-diem/chot" onsubmit="return confirm('Chốt xong không sửa được. Chốt?')">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="lopHocPhanId" value="${bang.lop.id}">
        <button class="nut nut-xanh">Chốt</button>
    </form>
</c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
