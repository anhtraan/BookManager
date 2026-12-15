<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Quản lý người dùng - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý người dùng</h1>

<div class="card">
    <h2>Danh sách tài khoản (${users.size()})</h2>
    <div class="table-responsive">
    <table class="responsive-table">
        <thead>
            <tr>
                <th>ID</th>
                <th>Họ tên</th>
                <th>Số điện thoại</th>
                <th>Vai trò</th>
                <th>Trạng thái</th>
                <th>Đang mượn / chờ</th>
                <th>Tổng phiếu mượn</th>
                <th>Ngày tạo</th>
                <th>Thao tác</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="u" items="${users}">
                <tr>
                    <td data-label="ID">#${u.userId}</td>
                    <td data-label="Họ tên"><strong><c:out value="${u.fullName}"/></strong></td>
                    <td data-label="Số điện thoại"><c:out value="${u.phoneNumber}"/></td>
                    <td data-label="Vai trò">
                        <c:choose>
                            <c:when test="${u.role == 'ADMIN'}"><span class="badge badge-blue">ADMIN</span></c:when>
                            <c:otherwise><span class="badge badge-gray">USER</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td data-label="Trạng thái">
                        <c:choose>
                            <c:when test="${u.status == 'ACTIVE'}"><span class="badge badge-green">ACTIVE</span></c:when>
                            <c:otherwise><span class="badge badge-red">LOCKED</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td data-label="Đang mượn / chờ">${u.activeBorrows}</td>
                    <td data-label="Tổng phiếu mượn">${u.totalBorrows}</td>
                    <td data-label="Ngày tạo"><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy"/></td>
                    <td class="actions-cell" data-label="Thao tác">
                        <c:choose>
                            <c:when test="${u.userId == sessionScope.currentUser.userId}">
                                <span class="muted">(Tài khoản hiện tại)</span>
                            </c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${u.status == 'ACTIVE'}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users"
                                              onsubmit="return confirm('Khóa tài khoản này?');">
                                            <input type="hidden" name="action" value="lock">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <button type="submit" class="btn btn-sm btn-warning">Khóa</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users">
                                            <input type="hidden" name="action" value="unlock">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <button type="submit" class="btn btn-sm btn-success">Mở khóa</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>

                                <form method="post" action="${pageContext.request.contextPath}/admin/users"
                                      onsubmit="return confirm('Xóa tài khoản này?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="userId" value="${u.userId}">
                                    <button type="submit" class="btn btn-sm btn-danger"
                                            <c:if test="${u.totalBorrows > 0}">disabled title="Chỉ xóa được tài khoản chưa có phiếu mượn nào"</c:if>>
                                                Xóa
                                            </button>
                                    </form>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

