<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Danh mục sách - Thư viện"/>
</jsp:include>

<h1 class="page-title">Danh mục &amp; Tìm kiếm sách</h1>

<div class="card">
    <form class="form-inline" method="get" action="${pageContext.request.contextPath}/books">
        <div class="form-group" style="flex: 1; min-width: 220px;">
            <label for="keyword">Tên sách hoặc tác giả</label>
            <input type="text" id="keyword" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Nhập tên sách hoặc tác giả...">
        </div>
        <div class="form-group" style="min-width: 200px;">
            <label for="categoryId">Thể loại</label>
            <select id="categoryId" name="categoryId">
                <option value="">-- Tất cả thể loại --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.categoryId}" <c:if test="${selectedCategoryId == cat.categoryId}">selected</c:if>>
                        <c:out value="${cat.categoryName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Tìm kiếm</button>
        <a href="${pageContext.request.contextPath}/books" class="btn btn-secondary">Đặt lại</a>
    </form>
</div>

<c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'USER'}">
    <div class="alert alert-info">
        Hạn mức mượn hiện tại của bạn: <strong>${activeQuota} / 5</strong> cuốn (tính cả phiếu chờ duyệt và đang mượn).
        <a href="${pageContext.request.contextPath}/user/borrows" style="margin-left: 8px; font-weight: 600;">Xem sách của tôi &rarr;</a>
    </div>
</c:if>

<div class="card">
    <h2>Kết quả (${books.size()} tựa sách)</h2>
    <c:choose>
        <c:when test="${empty books}">
            <p class="muted">Không tìm thấy tựa sách nào phù hợp.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Tên sách</th>
                        <th>Tác giả</th>
                        <th>Thể loại</th>
                        <th>Mô tả</th>
                        <th>Số lượng</th>
                        <th>Còn rảnh</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${books}">
                        <tr>
                            <td class="book-title-cell">
                              <div class="book-info">
                                <c:choose>
                                    <c:when test="${not empty b.imageUrl}">
                                        <c:set var="coverSrc" value="${b.externalImage ? b.imageUrl : pageContext.request.contextPath.concat('/').concat(b.imageUrl)}"/>
                                        <img class="book-cover" src="<c:out value='${coverSrc}'/>" alt="<c:out value='${b.title}'/>" loading="lazy"
                                             onerror="this.outerHTML='&lt;div class=&quot;book-cover book-cover-empty&quot;&gt;Chưa có ảnh bìa&lt;/div&gt;'">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="book-cover book-cover-empty">Chưa có ảnh bìa</div>
                                    </c:otherwise>
                                </c:choose>
                                <strong><c:out value="${b.title}"/></strong>
                              </div>
                            </td>
                            <td><c:out value="${b.author}"/></td>
                            <td><span class="badge badge-blue"><c:out value="${b.categoryName}"/></span></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty b.description}">
                                        <c:out value="${b.description}"/>
                                    </c:when>
                                    <c:otherwise><span class="muted">Không có mô tả</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>${b.totalCopies}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.availableCopies > 0}">
                                        <span class="badge badge-green">${b.availableCopies} cuốn rảnh</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-red">Hết sách rảnh</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${sessionScope.currentUser == null}">
                                        <a href="${pageContext.request.contextPath}/login" class="btn btn-sm btn-primary">Đăng nhập để mượn</a>
                                    </c:when>
                                    <c:when test="${sessionScope.currentUser.role == 'USER'}">
                                        <form method="post" action="${pageContext.request.contextPath}/user/borrow" style="display:inline;">
                                            <input type="hidden" name="bookId" value="${b.bookId}">
                                            <button type="submit" class="btn btn-sm btn-success"
                                                    <c:if test="${activeQuota >= 5}">disabled title="Đã đạt tối đa 5 cuốn"</c:if>>
                                                Đăng ký mượn
                                            </button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${pageContext.request.contextPath}/admin/copies?bookId=${b.bookId}" class="btn btn-sm btn-secondary">Xem bản sao</a>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

