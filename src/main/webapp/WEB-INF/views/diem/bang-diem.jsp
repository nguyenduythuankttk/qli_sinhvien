<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Điểm"/></jsp:include>
<c:forEach items="${ds}" var="hk">
    <section class="hoc-ky">
        <h2><c:out value='${hk.hocKy}'/></h2>
        <c:if test="${not empty hk.gpa}">
            <p class="gpa"><span>Hệ 4 <strong>${hk.gpa.he4}</strong></span><span>Hệ 10 <strong>${hk.gpa.he10}</strong></span><span>TC <strong>${hk.gpa.tinChi}</strong></span></p>
        </c:if>
<div class="cuon">
    <table>
        <thead><tr><th>Học phần</th><th>TC</th><th>Hệ 10</th><th>Hệ 4</th><th>Chữ</th></tr></thead>
        <tbody>
        <c:forEach items="${hk.mon}" var="d" varStatus="stt">
            <tr>
                <td><c:out value='${d.hocPhan}'/></td>
                <td>${d.soTinChi}</td>
                <td>${d.tong()}</td>
                <td>${d.he4()}</td>
                <td><strong>${d.chu()}</strong></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
<c:if test="${empty hk.mon}"><p class="trong">Trống</p></c:if>
    </section>
</c:forEach>
<c:if test="${empty ds}"><p class="trong">Trống</p></c:if>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
