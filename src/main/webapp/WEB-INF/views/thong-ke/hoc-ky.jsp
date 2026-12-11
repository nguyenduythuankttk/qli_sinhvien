<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Thống kê"/></jsp:include>
<form class="thanh" method="get"><label>Học kỳ<select name="hocKyId">
<c:forEach items="${ds.cacKy}" var="ky"><option value="${ky.id}" ${ky.id eq ds.hocKyId ? 'selected' : ''}><c:out value="${ky.ten}"/></option></c:forEach>
</select></label><button class="nut">Xem</button></form>
<p>Sinh viên: <strong>${ds.soLuong.sinhVien}</strong> · Lớp học phần: <strong>${ds.soLuong.lop}</strong></p>
<div class="cuon"><table><caption>Kết quả lớp đã chốt điểm</caption>
<thead><tr><th>Học phần</th><th>Đạt</th><th>Tổng</th><th>Tỉ lệ đạt</th></tr></thead><tbody>
<c:forEach items="${ds.mon}" var="m"><tr><td><c:out value="${m.ten}"/></td><td>${m.dat}</td><td>${m.tong}</td><td>${m.tiLe()}%</td></tr></c:forEach>
<c:if test="${empty ds.mon}"><tr><td colspan="4">Trống</td></tr></c:if></tbody></table></div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
