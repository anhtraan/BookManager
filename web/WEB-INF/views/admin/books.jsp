<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý đầu sách - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý đầu sách</h1>

<div class="card">
    <c:choose>
        <c:when test="${editBook != null}">
            <h2>Cập nhật đầu sách #${editBook.bookId}</h2>
            <form method="post" action="${pageContext.request.contextPath}/admin/books">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="bookId" value="${editBook.bookId}">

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
                    <div class="form-group" style="width: 150px;">
                        <label for="totalCopies">Tổng số cuốn</label>
                        <input type="number" id="totalCopies" name="totalCopies" min="0" max="500" required value="${editBook.totalCopies}">
                    </div>
                </div>
                <div class="stock-note" style="margin-bottom: 12px;">
                    Tổng số cuốn: ${editBook.totalCopies} = Số lượng ${editBook.availableCopies} + Đã mượn ${editBook.borrowedCopies}.
                    Tăng tổng số cuốn sẽ thêm cuốn mới vào kho; giảm chỉ xóa được các cuốn đang trong kho và chưa từng được mượn.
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
                    <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
                    <a href="${pageContext.request.contextPath}/admin/books" class="btn btn-secondary">Hủy sửa</a>
                </div>
            </form>
        </c:when>
        <c:otherwise>
            <div class="page-header-row" style="margin-bottom: 12px;">
                <h2 style="margin-bottom: 0;">Thêm các sách mới vào kho</h2>
                <button type="button" class="btn btn-sm btn-secondary" onclick="addBookRow()">+ Thêm dòng sách</button>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/admin/books">
                <input type="hidden" name="action" value="add">
                <div id="batchBooksContainer">
                    <div class="batch-book-row">
                        <div class="batch-book-header">
                            <strong class="row-label">Sách mới #1</strong>
                            <button type="button" class="btn btn-sm btn-danger remove-row-btn" style="display:none;" onclick="removeBookRow(this)">Xóa dòng</button>
                        </div>
                        <div class="form-inline" style="margin-bottom: 12px;">
                            <div class="form-group" style="flex: 2; min-width: 200px;">
                                <label>Tên sách</label>
                                <input type="text" name="title" required placeholder="Nhập tên sách...">
                            </div>
                            <div class="form-group" style="flex: 1; min-width: 160px;">
                                <label>Tác giả</label>
                                <input type="text" name="author" required placeholder="Nhập tên tác giả...">
                            </div>
                            <div class="form-group" style="flex: 1; min-width: 160px;">
                                <label>Thể loại</label>
                                <select name="categoryId" required>
                                    <option value="">-- Chọn thể loại --</option>
                                    <c:forEach var="cat" items="${categories}">
                                        <option value="${cat.categoryId}"><c:out value="${cat.categoryName}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group" style="width: 130px;">
                                <label>Tổng số cuốn</label>
                                <input type="number" name="initialCopies" min="0" max="100" value="1" required>
                            </div>
                        </div>
                        <div class="form-inline">
                            <div class="form-group" style="flex: 2; min-width: 220px;">
                                <label>Mô tả (tùy chọn)</label>
                                <input type="text" name="description" placeholder="Mô tả ngắn về sách...">
                            </div>
                            <div class="form-group" style="flex: 1; min-width: 200px;">
                                <label>Ảnh bìa (tùy chọn)</label>
                                <input type="text" name="imageUrl" maxlength="500" placeholder="images/books/ten-anh.jpg hoặc https://...">
                            </div>
                        </div>
                    </div>
                </div>
                <div class="actions-cell">
                    <button type="submit" class="btn btn-primary">Lưu các sách mới</button>
                    <button type="button" class="btn btn-secondary" onclick="addBookRow()">+ Thêm dòng sách</button>
                </div>
            </form>
            <script>
                function renumberBookRows() {
                    var rows = document.querySelectorAll('#batchBooksContainer .batch-book-row');
                    rows.forEach(function (row, idx) {
                        row.querySelector('.row-label').textContent = 'Sách mới #' + (idx + 1);
                        var btn = row.querySelector('.remove-row-btn');
                        btn.style.display = rows.length > 1 ? 'inline-block' : 'none';
                    });
                }
                function addBookRow() {
                    var container = document.getElementById('batchBooksContainer');
                    var first = container.querySelector('.batch-book-row');
                    var clone = first.cloneNode(true);
                    clone.querySelectorAll('input[type="text"]').forEach(function (inp) { inp.value = ''; });
                    clone.querySelectorAll('input[type="number"]').forEach(function (inp) { inp.value = '1'; });
                    clone.querySelectorAll('select').forEach(function (sel) { sel.selectedIndex = 0; });
                    container.appendChild(clone);
                    renumberBookRows();
                }
                function removeBookRow(btn) {
                    var container = document.getElementById('batchBooksContainer');
                    if (container.querySelectorAll('.batch-book-row').length > 1) {
                        btn.closest('.batch-book-row').remove();
                        renumberBookRows();
                    }
                }
            </script>
        </c:otherwise>
    </c:choose>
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
    <div class="table-responsive">
    <table class="responsive-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Tên sách</th>
                <th>Tác giả</th>
                <th>Thể loại</th>
                <th>Số lượng</th>
                <th>Đã mượn</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="b" items="${books}">
                <tr>
                    <td data-label="ID">#${b.bookId}</td>
                    <td class="book-title-cell" data-label="Tên sách">
                      <div class="book-info">
                        <c:choose>
                            <c:when test="${not empty b.imageUrl}">
                                <c:set var="coverSrc" value="${b.externalImage ? b.imageUrl : pageContext.request.contextPath.concat('/').concat(b.imageUrl)}"/>
                                <img class="book-cover" src="<c:out value='${coverSrc}'/>" alt="<c:out value='${b.title}'/>" loading="lazy">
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
                    <td data-label="Tác giả"><c:out value="${b.author}"/></td>
                    <td data-label="Thể loại"><span class="badge badge-blue"><c:out value="${b.categoryName}"/></span></td>
                    <td data-label="Số lượng">${b.availableCopies}</td>
                    <td data-label="Đã mượn">${b.borrowedCopies}</td>
                    <td class="actions-cell" data-label="Thao tác">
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
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

