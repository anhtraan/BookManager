<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý bản sao sách - Admin"/>
</jsp:include>

<p style="margin-bottom: 12px;">
    <a href="${pageContext.request.contextPath}/admin/books">&larr; Quay lại danh sách đầu sách</a>
</p>

<div class="card">
    <h2><c:out value="${book.title}"/></h2>
    <p class="muted">
        Tác giả: <strong><c:out value="${book.author}"/></strong> &bull;
        Thể loại: <strong><c:out value="${book.categoryName}"/></strong> &bull;
        Tổng chưa mất: <strong>${book.totalCopies}</strong> &bull;
        Còn rảnh: <strong>${book.availableCopies}</strong> &bull;
        Đã mất: <strong>${book.lostCopies}</strong>
    </p>
</div>

<div class="card">
    <h3>Thêm bản sao mới</h3>
    <form class="form-inline" method="post" action="${pageContext.request.contextPath}/admin/copies">
        <input type="hidden" name="action" value="add">
        <input type="hidden" name="bookId" value="${book.bookId}">
        <div class="form-group" style="min-width: 240px;">
            <label for="barcode">Mã vạch (không trùng)</label>
            <input type="text" id="barcode" name="barcode" required placeholder="Ví dụ: BK001-04">
        </div>
        <button type="submit" class="btn btn-primary">Thêm bản sao</button>
    </form>
</div>

<div class="card">
    <h3>Danh sách từng cuốn (${copies.size()} bản)</h3>
    <c:choose>
        <c:when test="${empty copies}">
            <p class="muted">Chưa có bản sao vật lý nào cho đầu sách này.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Copy ID</th>
                        <th>Mã vạch</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="cp" items="${copies}">
                        <tr>
                            <td>#${cp.copyId}</td>
                            <td><code><c:out value="${cp.barcode}"/></code></td>
                            <td>
                                <c:choose>
                                    <c:when test="${cp.status == 'AVAILABLE'}"><span class="badge badge-green">Rảnh (AVAILABLE)</span></c:when>
                                    <c:when test="${cp.status == 'BORROWED'}"><span class="badge badge-yellow">Đang mượn (BORROWED)</span></c:when>
                                    <c:when test="${cp.status == 'LOST'}"><span class="badge badge-red">Đã mất (LOST)</span></c:when>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${cp.status == 'AVAILABLE'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/copies"
                                              onsubmit="return confirm('Xóa bản sao này?');">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="bookId" value="${book.bookId}">
                                            <input type="hidden" name="copyId" value="${cp.copyId}">
                                            <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="muted">Không thể xóa</span>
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

