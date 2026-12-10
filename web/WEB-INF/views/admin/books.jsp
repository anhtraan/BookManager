<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý đầu sách - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý đầu sách</h1>

<div class="card">
    <h2>
        <c:choose>
            <c:when test="${editBook != null}">Cập nhật đầu sách #${editBook.bookId}</c:when>
            <c:otherwise>Thêm đầu sách mới</c:otherwise>
        </c:choose>
    </h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/books">
        <c:choose>
            <c:when test="${editBook != null}">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="bookId" value="${editBook.bookId}">
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="add">
            </c:otherwise>
        </c:choose>

        <div class="form-inline" style="margin-bottom: 12px;">
            <div class="form-group" style="flex: 2; min-width: 220px;">
                <label for="title">Tên sách</label>
                <input type="text" id="title" name="title" required value="<c:out value='${editBook.title}'/>" placeholder="Nhập tên sách...">
            </div>
            <div class="form-group" style="flex: 1; min-width: 180px;">
                <label for="author">Tác giả</label>
                <input type="text" id="author" name="author" required value="<c:out value='${editBook.author}'/>" placeholder="Nhập tên tác giả...">
            </div>
            <div class="form-group" style="flex: 1; min-width: 180px;">
                <label for="categoryIdForm">Thể loại</label>
                <select id="categoryIdForm" name="categoryId" required>
                    <option value="">-- Chọn thể loại --</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryId}" <c:if test="${editBook.categoryId == cat.categoryId}">selected</c:if>>
                            <c:out value="${cat.categoryName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="form-group">
            <label for="description">Mô tả (tùy chọn)</label>
            <textarea id="description" name="description" rows="2" placeholder="Mô tả ngắn về sách..."><c:out value="${editBook.description}"/></textarea>
        </div>

        <div class="form-group">
            <label for="imageUrl">Ảnh bìa (tùy chọn)</label>
            <input type="text" id="imageUrl" name="imageUrl" maxlength="500" value="<c:out value='${editBook.imageUrl}'/>"
                   placeholder="images/books/ten-anh.jpg hoặc https://...">
        </div>

        <div class="actions-cell">
            <button type="submit" class="btn btn-primary">
                <c:choose>
                    <c:when test="${editBook != null}">Lưu thay đổi</c:when>
                    <c:otherwise>Thêm đầu sách</c:otherwise>
                </c:choose>
            </button>
            <c:if test="${editBook != null}">
                <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-secondary">Hủy sửa</a>
            </c:if>
        </div>
    </form>
</div>

<div class="card">
    <form class="form-inline" method="get" action="${pageContext.request.contextPath}/admin/books" style="margin-bottom: 14px;">
        <div class="form-group" style="flex: 1; min-width: 200px;">
            <label for="kw">Lọc theo tên / tác giả</label>
            <input type="text" id="kw" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Tìm kiếm...">
        </div>
        <div class="form-group" style="min-width: 180px;">
            <label for="catFilter">Thể loại</label>
            <select id="catFilter" name="categoryId">
                <option value="">-- Tất cả --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.categoryId}" <c:if test="${selectedCategoryId == cat.categoryId}">selected</c:if>>
                        <c:out value="${cat.categoryName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Lọc</button>
        <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-secondary">Đặt lại</a>
    </form>

    <h2>Danh sách đầu sách (${books.size()})</h2>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Tên sách</th>
                <th>Tác giả</th>
                <th>Thể loại</th>
                <th>Chưa mất</th>
                <th>Còn rảnh</th>
                <th>Đã mất</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="b" items="${books}">
                <tr>
                    <td>#${b.bookId}</td>
                    <td class="book-title-cell">
                      <div class="book-info">
                        <c:choose>
                            <c:when test="${not empty b.imageUrl}">
                                <c:set var="coverSrc" value="${b.externalImage ? b.imageUrl : pageContext.request.contextPath.concat('/').concat(b.imageUrl)}"/>
                                <img class="book-cover" src="<c:out value='${coverSrc}'/>" alt="" loading="lazy">
                            </c:when>
                            <c:otherwise>
                                <div class="book-cover book-cover-empty">Chưa có ảnh</div>
                            </c:otherwise>
                        </c:choose>
                        <div>
                            <strong><c:out value="${b.title}"/></strong>
                            <c:if test="${b.totalCopies == 0 && b.lostCopies > 0}">
                                <br><span class="badge badge-red">Đã ẩn khỏi danh mục (mất hết)</span>
                            </c:if>
                        </div>
                      </div>
                    </td>
                    <td><c:out value="${b.author}"/></td>
                    <td><span class="badge badge-blue"><c:out value="${b.categoryName}"/></span></td>
                    <td>${b.totalCopies}</td>
                    <td><span class="badge badge-green">${b.availableCopies}</span></td>
                    <td><span class="badge badge-gray">${b.lostCopies}</span></td>
                    <td class="actions-cell">
                        <a href="${pageContext.request.contextPath}/admin/copies?bookId=${b.bookId}" class="btn btn-sm btn-primary">Quản lý bản sao</a>
                        <a href="${pageContext.request.contextPath}/admin/books?editId=${b.bookId}" class="btn btn-sm btn-warning">Sửa</a>
                        <form method="post" action="${pageContext.request.contextPath}/admin/books"
                              onsubmit="return confirm('Xóa đầu sách này?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="bookId" value="${b.bookId}">
                            <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

