<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Danh mục sách - Thư viện"/>
</jsp:include>

<div class="page-header-row">
    <h1 class="page-title">Kho sách &amp; Tìm kiếm sách</h1>
    <div class="actions-cell">
        <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'USER'}">
            <a href="${pageContext.request.contextPath}/user/borrows#create-borrow" class="btn btn-success">+ Tạo đơn mượn</a>
        </c:if>
        <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-primary">+ Thêm sách mới</a>
            <a href="${pageContext.request.contextPath}/admin/borrows" class="btn btn-success">+ Tạo đơn mượn</a>
        </c:if>
    </div>
</div>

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
            <div class="table-responsive">
            <table class="responsive-table">
                <thead>
                    <tr>
                        <th>Tên sách</th>
                        <th>Tác giả</th>
                        <th>Thể loại</th>
                        <th>Mô tả</th>
                        <c:choose>
                            <c:when test="${sessionScope.currentUser.role == 'ADMIN'}">
                                <th>Số lượng</th>
                                <th>Đã mượn</th>
                            </c:when>
                            <c:otherwise>
                                <th>Tổng số cuốn</th>
                                <th>Kho sách (Còn lại)</th>
                            </c:otherwise>
                        </c:choose>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${books}">
                        <tr>
                            <td class="book-title-cell" data-label="Tên sách">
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
                            <td data-label="Tác giả"><c:out value="${b.author}"/></td>
                            <td data-label="Thể loại"><span class="badge badge-blue"><c:out value="${b.categoryName}"/></span></td>
                            <td class="cell-stack" data-label="Mô tả">
                                <c:choose>
                                    <c:when test="${not empty b.description}">
                                        <c:out value="${b.description}"/>
                                    </c:when>
                                    <c:otherwise><span class="muted">Không có mô tả</span></c:otherwise>
                                </c:choose>
                            </td>
                            <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                            <td data-label="Số lượng">${b.availableCopies}</td>
                            <td data-label="Đã mượn">${b.borrowedCopies}</td>
                            </c:if>
                            <c:if test="${sessionScope.currentUser.role != 'ADMIN'}">
                            <td data-label="Tổng số cuốn">${b.totalCopies}</td>
                            <td data-label="Kho sách (Còn lại)">
                                <c:choose>
                                    <c:when test="${b.remainingCopies > 0}">
                                        <span class="badge badge-green">Còn ${b.remainingCopies} cuốn</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-red">Đã hết</span>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${b.pendingCopies > 0}">
                                    <div class="stock-note">(${b.pendingCopies} đang chờ duyệt)</div>
                                </c:if>
                            </td>
                            </c:if>
                            <td class="cell-actions" data-label="Thao tác">
                                <c:choose>
                                    <c:when test="${sessionScope.currentUser == null}">
                                        <c:choose>
                                            <c:when test="${b.outOfStock}">
                                                <button type="button" class="btn btn-sm btn-secondary" disabled>Đã hết</button>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${pageContext.request.contextPath}/login" class="btn btn-sm btn-primary">Đăng nhập để mượn</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:when>
                                    <c:when test="${sessionScope.currentUser.role == 'USER'}">
                                        <c:choose>
                                            <c:when test="${activeBookIds != null && activeBookIds.contains(b.bookId)}">
                                                <button type="button" class="btn btn-sm btn-secondary" disabled>Đang mượn / chờ</button>
                                            </c:when>
                                            <c:when test="${b.outOfStock}">
                                                <button type="button" class="btn btn-sm btn-secondary" disabled>Đã hết</button>
                                            </c:when>
                                            <c:when test="${activeQuota >= 5}">
                                                <button type="button" class="btn btn-sm btn-secondary" disabled title="Đã đạt tối đa 5 cuốn">Đủ hạn mức (5)</button>
                                            </c:when>
                                            <c:otherwise>
                                                <form method="post" action="${pageContext.request.contextPath}/user/borrow" style="display:inline;">
                                                    <input type="hidden" name="bookId" value="${b.bookId}">
                                                    <button type="submit" class="btn btn-sm btn-success">Đăng ký mượn</button>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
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
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

