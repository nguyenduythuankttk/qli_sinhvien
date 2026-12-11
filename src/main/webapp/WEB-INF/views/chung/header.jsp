<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.tieuDe}"/> · Đào tạo</title>
    <link rel="stylesheet" href="${goc}/css/style.css">
</head>
<body>
<header class="dau-trang">
    <div class="khung">
        <a class="ten-trang" href="${goc}/trang-chu">ĐÀO TẠO</a>
        <c:if test="${not empty nguoiDung}">
            <nav class="menu" aria-label="Menu">
                <c:forEach items="${nguoiDung.menu()}" var="muc">
                    <c:choose>
                        <c:when test="${empty muc.con}">
                            <a href="${goc}${muc.url}" ${muc.url eq gocTrang ? 'aria-current="page"' : ''}>${muc.ten}</a>
                        </c:when>
                        <c:otherwise>
                            <details class="tha-xuong">
                                <summary>${muc.ten}</summary>
                                <div>
                                    <c:forEach items="${muc.con}" var="con">
                                        <a href="${goc}${con.url}" ${con.url eq gocTrang ? 'aria-current="page"' : ''}>${con.ten}</a>
                                    </c:forEach>
                                </div>
                            </details>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>
            </nav>
            <a class="thong-bao-menu" href="${goc}/thong-bao" ${gocTrang eq '/thong-bao' ? 'aria-current="page"' : ''}>
                <span aria-hidden="true">🔔</span><span class="an">Thông báo</span>
                <c:if test="${nguoiDung.thongBaoChuaDoc gt 0}"><span class="dem">${nguoiDung.thongBaoChuaDoc}<span class="an"> chưa đọc</span></span></c:if>
            </a>
            <details class="tha-xuong nguoi-dung">
                <summary><c:out value="${nguoiDung.ten}"/></summary>
                <div>
                    <c:if test="${nguoiDung.coHoSo()}"><a href="${goc}/ho-so">Hồ sơ</a></c:if>
                    <a href="${goc}/doi-mat-khau">Mật khẩu</a>
                    <form method="post" action="${goc}/dang-xuat">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <button>Thoát</button>
                    </form>
                </div>
            </details>
        </c:if>
    </div>
</header>
<main class="khung">
    <h1><c:out value="${param.tieuDe}"/></h1>
    <c:choose>
        <c:when test="${not empty loi}"><p class="bao bao-loi" role="alert"><c:out value="${loi}"/></p></c:when>
        <c:when test="${param.tb eq 'luu'}"><p class="bao bao-tot" role="status">Đã lưu</p></c:when>
        <c:when test="${param.tb eq 'xoa'}"><p class="bao bao-tot" role="status">Đã xoá</p></c:when>
        <c:when test="${param.tb eq 'nop'}"><p class="bao bao-tot" role="status">Đã nộp</p></c:when>
        <c:when test="${param.tb eq 'chot'}"><p class="bao bao-tot" role="status">Đã chốt</p></c:when>
        <c:when test="${param.tb eq 'duyet'}"><p class="bao bao-tot" role="status">Đã duyệt</p></c:when>
        <c:when test="${param.tb eq 'tu-choi'}"><p class="bao bao-tot" role="status">Đã từ chối</p></c:when>
        <c:when test="${param.tb eq 'huy'}"><p class="bao bao-tot" role="status">Đã huỷ</p></c:when>
    </c:choose>
