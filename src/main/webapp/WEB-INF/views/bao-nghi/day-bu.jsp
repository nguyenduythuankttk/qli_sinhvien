<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Dạy bù"/></jsp:include>
<p class="phu-de"><c:out value="${deXuat.don.buoi.maLop}"/> · Nghỉ ngày ${deXuat.don.ngay}</p>
<form class="bieu-mau" method="post" action="${goc}/bao-nghi/day-bu">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="baoNghiId" value="${deXuat.don.id}">
    <label>Ngày bù
        <input type="date" name="ngay" value="<c:out value='${form.ngay}'/>" min="${deXuat.don.ngay.plusDays(1)}" max="${deXuat.don.buoi.hocDen}" required>
    </label>
    <label>Phòng
        <select name="phongId" required>
            <option value="">Chọn</option>
            <c:forEach items="${deXuat.phong}" var="phong">
                <option value="${phong.id}" ${form.phongId eq phong.id ? 'selected' : ''}><c:out value="${phong.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Tiết đầu<input type="number" name="tietBatDau" min="1" max="12" value="<c:out value='${form.tietBatDau}'/>" required></label>
    <label>Tiết cuối<input type="number" name="tietKetThuc" min="1" max="12" value="<c:out value='${form.tietKetThuc}'/>" required></label>
    <button class="nut">Gửi đơn</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
