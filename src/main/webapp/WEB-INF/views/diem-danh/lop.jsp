<jsp:include page="/WEB-INF/views/chung/header.jsp"><jsp:param name="tieuDe" value="Điểm danh"/></jsp:include>
<div class="cuon"><table><thead><tr><th>Lớp</th><th>Học phần</th><th>Học kỳ</th><th>Sĩ số</th></tr></thead><tbody>
<c:forEach items="${ds}" var="lop"><tr>
    <td><a href="${goc}/diem-danh/buoi?lopHocPhanId=${lop.id}"><c:out value="${lop.ma}"/></a></td>
    <td><c:out value="${lop.hocPhan}"/></td><td><c:out value="${lop.hocKy}"/></td><td>${lop.siSo}</td>
</tr></c:forEach>
<c:if test="${empty ds}"><tr><td colspan="4">Trống</td></tr></c:if>
</tbody></table></div>
<jsp:include page="/WEB-INF/views/chung/footer.jsp"/>
