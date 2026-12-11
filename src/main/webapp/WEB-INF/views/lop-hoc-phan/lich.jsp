<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Xếp lịch"/></jsp:include>
<p class="phu-de"><c:out value="${chiTiet.lop.ma}"/> · <c:out value="${chiTiet.lop.hocPhan}"/></p>
<div class="cuon">
    <table>
        <thead><tr><th>Thứ</th><th>Tiết</th><th>Phòng</th><th>Thao tác</th></tr></thead>
        <tbody>
        <c:forEach items="${chiTiet.lich}" var="lich">
            <tr>
                <td>${lich.thu eq 8 ? 'Chủ nhật' : lich.thu}</td>
                <td>${lich.tiet.batDau}–${lich.tiet.ketThuc}</td>
                <td><c:out value="${lich.phong}"/></td>
                <td class="cuoi">
                    <form method="post" action="${goc}/lop-hoc-phan/lich/xoa" onsubmit="return confirm('Xoá?')">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="lopHocPhanId" value="${chiTiet.lop.id}">
                        <input type="hidden" name="lichHocId" value="${lich.id}">
                        <button class="nut nut-nho nut-do">Xoá</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<form class="bieu-mau" method="post" action="${goc}/lop-hoc-phan/lich/them">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="lopHocPhanId" value="${chiTiet.lop.id}">
    <label>Phòng
        <select name="phongId" required>
            <option value="">Chọn</option>
            <c:forEach items="${chiTiet.phong}" var="phong">
                <option value="${phong.id}" ${form.phongId eq phong.id ? 'selected' : ''}><c:out value="${phong.ten}"/></option>
            </c:forEach>
        </select>
    </label>
    <label>Thứ
        <select name="thu">
            <c:forEach begin="2" end="8" var="thu">
                <option value="${thu}" ${form.thu eq thu ? 'selected' : ''}>${thu eq 8 ? 'Chủ nhật' : thu}</option>
            </c:forEach>
        </select>
    </label>
    <label>Tiết đầu<input type="number" min="1" max="12" name="tietBatDau" value="<c:out value='${form.tietBatDau}'/>" required></label>
    <label>Tiết cuối<input type="number" min="1" max="12" name="tietKetThuc" value="<c:out value='${form.tietKetThuc}'/>" required></label>
    <button class="nut">Thêm lịch</button>
</form>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
