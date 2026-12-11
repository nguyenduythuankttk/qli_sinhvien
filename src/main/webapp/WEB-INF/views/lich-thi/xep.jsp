<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Xếp lịch thi"/></jsp:include>
<form method="post" class="thanh">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <label>Lớp học phần<select name="lopHocPhanId" required><c:forEach items="${xep.lop}" var="lop">
        <option value="${lop.lopHocPhanId}" ${param.lopHocPhanId eq lop.lopHocPhanId ? 'selected' : ''}><c:out value="${lop.ma}"/></option>
    </c:forEach></select></label>
    <label>Phòng<select name="phongId" required><c:forEach items="${xep.phong}" var="p">
        <option value="${p.id}" ${param.phongId eq p.id ? 'selected' : ''}><c:out value="${p.ten}"/></option>
    </c:forEach></select></label>
    <label>Ngày thi<input type="date" name="ngay" value="<c:out value='${param.ngay}'/>" required></label>
    <label>Tiết đầu<input type="number" min="1" max="12" name="tietBatDau" value="<c:out value='${param.tietBatDau}'/>" required></label>
    <label>Tiết cuối<input type="number" min="1" max="12" name="tietKetThuc" value="<c:out value='${param.tietKetThuc}'/>" required></label>
    <button class="nut">Lưu</button>
</form>
<div class="cuon"><table><thead><tr><th>Lớp</th><th>Học phần</th><th>Ngày thi</th><th>Tiết</th><th>Phòng</th></tr></thead><tbody>
<c:forEach items="${xep.lop}" var="l"><tr><td><c:out value="${l.ma}"/></td><td><c:out value="${l.hocPhan}"/></td>
    <td><c:out value="${l.ngay}" default="Chưa xếp"/></td><td><c:if test="${not empty l.ngay}">${l.tietBatDau}–${l.tietKetThuc}</c:if></td>
    <td><c:out value="${l.phong}"/></td></tr></c:forEach>
</tbody></table></div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
