<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Thông báo"/></jsp:include>
<c:if test="${empty ds.dong}"><p class="trong">Trống</p></c:if>
<c:if test="${not empty ds.dong}">
    <div class="cuon"><table>
        <thead><tr><th>Thông báo</th><th>Ngày gửi</th><th>Trạng thái</th></tr></thead>
        <tbody>
        <c:forEach items="${ds.dong}" var="tb">
            <tr>
                <td><a href="${goc}/thong-bao/chi-tiet?thongBaoId=${tb.id}"><c:out value="${tb.tieuDe}"/></a></td>
                <td>${tb.taoLuc.toLocalDate()}</td>
                <td><span class="nhan ${empty tb.docLuc ? 'nhan-tot' : ''}">${empty tb.docLuc ? 'Chưa đọc' : 'Đã đọc'}</span></td>
            </tr>
        </c:forEach>
        </tbody>
    </table></div>
</c:if>
<jsp:include page="/WEB-INF/views/chung/phan-trang.jsp"/>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
