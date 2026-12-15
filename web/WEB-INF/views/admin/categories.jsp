<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý thể loại - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý thể loại sách</h1>

<div class="card">
    <h2>
        <c:choose>
            <c:when test="${editCategory != null}">Cập nhật thể loại #${editCategory.categoryId}</c:when>
            <c:otherwise>Thêm thể loại mới</c:otherwise>
        </c:choose>
    </h2>
    <form class="form-inline" method="post" action="${pageContext.request.contextPath}/admin/categories">
        <c:choose>
            <c:when test="${editCategory != null}">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="categoryId" value="${editCategory.categoryId}">
            </c:when>
            <c:otherwise>
                <input type="hidden" name="action" value="add">
            </c:otherwise>
        </c:choose>
        <div class="form-group" style="flex: 1; min-width: 240px;">
            <label for="categoryName">Tên thể loại</label>
            <input type="text" id="categoryName" name="categoryName" required
                   value="<c:out value='${editCategory.categoryName}'/>" placeholder="Nhập tên thể loại...">
        </div>
        <button type="submit" class="btn btn-primary">
            <c:choose>
                <c:when test="${editCategory != null}">Lưu thay đổi</c:when>
                <c:otherwise>Thêm thể loại</c:otherwise>
            </c:choose>
        </button>
        <c:if test="${editCategory != null}">
            <a href="${pageContext.request.contextPath}/admin/categories" class="btn btn-secondary">Hủy</a>
        </c:if>
    </form>
</div>

<div class="card">
    <h2>Danh sách thể loại (${categories.size()})</h2>
    <div class="table-responsive">
    <table class="responsive-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Tên thể loại</th>
                <th>Số đầu sách</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="c" items="${categories}">
                <tr>
                    <td data-label="ID">#${c.categoryId}</td>
                    <td data-label="Tên thể loại"><strong><c:out value="${c.categoryName}"/></strong></td>
                    <td data-label="Số đầu sách">${c.bookCount}</td>
                    <td class="actions-cell" data-label="Thao tác">
                        <a href="${pageContext.request.contextPath}/admin/categories?editId=${c.categoryId}" class="btn btn-sm btn-warning">Sửa</a>
                        <form method="post" action="${pageContext.request.contextPath}/admin/categories"
                              onsubmit="return confirm('Xóa thể loại này?');">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="categoryId" value="${c.categoryId}">
                            <button type="submit" class="btn btn-sm btn-danger"
                                    <c:if test="${c.bookCount > 0}">disabled title="Còn đầu sách thuộc thể loại này"</c:if>>
                                Xóa
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

