<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="${thongBao.tieuDe}"/></jsp:include>
<dl class="ho-so">
    <dt>Ngày gửi</dt><dd>${thongBao.taoLuc.toLocalDate()}</dd>
    <dt>Nội dung</dt><dd><c:out value="${thongBao.noiDung}"/></dd>
</dl>
<div class="hanh-dong">
    <c:if test="${not empty thongBao.duongDan()}">
        <a class="nut nut-phu" href="<c:out value='${goc}${thongBao.duongDan()}'/>">Mở liên kết</a>
    </c:if>
    <c:if test="${empty thongBao.docLuc}">
        <form method="post" action="${goc}/thong-bao/doc">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="thongBaoId" value="${thongBao.id}">
            <button class="nut">Đã đọc</button>
        </form>
    </c:if>
    <a class="nut nut-phu" href="${goc}/thong-bao">Quay lại</a>
</div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
