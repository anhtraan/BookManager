<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Duyệt &amp; Theo dõi mượn trả - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý mượn trả sách</h1>

<!-- A3: Duyệt yêu cầu mượn -->
<div class="card">
    <h2>Yêu cầu chờ duyệt (${pendingList.size()})</h2>
    <c:choose>
        <c:when test="${empty pendingList}">
            <p class="muted">Không có yêu cầu mượn nào đang chờ duyệt.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Mã phiếu</th>
                        <th>Bạn đọc</th>
                        <th>Số điện thoại</th>
                        <th>Tựa sách</th>
                        <th>Ngày gửi</th>
                        <th>Cuốn rảnh</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${pendingList}">
                        <tr>
                            <td>#${b.borrowId}</td>
                            <td><strong><c:out value="${b.userFullName}"/></strong></td>
                            <td><c:out value="${b.userPhone}"/></td>
                            <td><c:out value="${b.bookTitle}"/></td>
                            <td><fmt:formatDate value="${b.requestDate}" pattern="dd/MM/yyyy"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.bookAvailableCopies > 0}">
                                        <span class="badge badge-green">${b.bookAvailableCopies} rảnh</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-red">0 rảnh</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="actions-cell">
                                <form method="post" action="${pageContext.request.contextPath}/admin/borrows">
                                    <input type="hidden" name="action" value="approve">
                                    <input type="hidden" name="borrowId" value="${b.borrowId}">
                                    <input type="hidden" name="filter" value="${filter}">
                                    <button type="submit" class="btn btn-sm btn-success"
                                            <c:if test="${b.bookAvailableCopies <= 0}">disabled title="Hết cuốn rảnh"</c:if>>
                                        Duyệt
                                    </button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/admin/borrows"
                                      onsubmit="return confirm('Từ chối yêu cầu mượn này?');">
                                    <input type="hidden" name="action" value="reject">
                                    <input type="hidden" name="borrowId" value="${b.borrowId}">
                                    <input type="hidden" name="filter" value="${filter}">
                                    <button type="submit" class="btn btn-sm btn-danger">Từ chối</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<!-- A4, A5, A6: Đang mượn & Theo dõi đến hạn / quá hạn -->
<div class="card">
    <h2>Phiếu đang mượn &amp; Theo dõi đến hạn (${borrowingList.size()})</h2>

    <div class="filter-tabs">
        <a href="${pageContext.request.contextPath}/admin/borrows?filter=all"
           class="filter-tab <c:if test='${filter == "all"}'>active</c:if>">Tất cả đang mượn</a>
        <a href="${pageContext.request.contextPath}/admin/borrows?filter=due_soon"
           class="filter-tab <c:if test='${filter == "due_soon"}'>active</c:if>">Sắp đến hạn (&le; 2 ngày)</a>
        <a href="${pageContext.request.contextPath}/admin/borrows?filter=overdue"
           class="filter-tab <c:if test='${filter == "overdue"}'>active</c:if>">Đã quá hạn</a>
    </div>

    <c:choose>
        <c:when test="${empty borrowingList}">
            <p class="muted">Không có phiếu đang mượn nào thuộc bộ lọc này.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Mã phiếu</th>
                        <th>Bạn đọc</th>
                        <th>Tên sách</th>
                        <th>Mã vạch</th>
                        <th>Ngày mượn</th>
                        <th>Hạn trả</th>
                        <th>Gia hạn</th>
                        <th>Tình trạng</th>
                        <th>Ghi nhận</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${borrowingList}">
                        <tr>
                            <td>#${b.borrowId}</td>
                            <td>
                                <strong><c:out value="${b.userFullName}"/></strong><br>
                                <span class="muted"><c:out value="${b.userPhone}"/></span>
                            </td>
                            <td><c:out value="${b.bookTitle}"/></td>
                            <td><code><c:out value="${b.barcode}"/></code></td>
                            <td><fmt:formatDate value="${b.borrowDate}" pattern="dd/MM/yyyy"/></td>
                            <td><strong><fmt:formatDate value="${b.dueDate}" pattern="dd/MM/yyyy"/></strong></td>
                            <td>${b.renewCount}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.overdue}">
                                        <span class="badge badge-red">Quá hạn (${-b.daysRemaining} ngày)</span>
                                    </c:when>
                                    <c:when test="${b.dueToday}">
                                        <span class="badge badge-yellow">Hạn cuối hôm nay</span>
                                    </c:when>
                                    <c:when test="${b.dueSoon}">
                                        <span class="badge badge-yellow">Sắp đến hạn (còn ${b.daysRemaining} ngày)</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-green">Bình thường (còn ${b.daysRemaining} ngày)</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="actions-cell">
                                <form method="post" action="${pageContext.request.contextPath}/admin/borrows">
                                    <input type="hidden" name="action" value="return">
                                    <input type="hidden" name="borrowId" value="${b.borrowId}">
                                    <input type="hidden" name="filter" value="${filter}">
                                    <button type="submit" class="btn btn-sm btn-primary">Trả sách</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/admin/borrows"
                                      onsubmit="return confirm('Xác nhận ghi nhận MẤT cuốn sách này?');">
                                    <input type="hidden" name="action" value="lost">
                                    <input type="hidden" name="borrowId" value="${b.borrowId}">
                                    <input type="hidden" name="filter" value="${filter}">
                                    <button type="submit" class="btn btn-sm btn-danger">Mất sách</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<!-- Lịch sử phiếu đã đóng -->
<div class="card">
    <h2>Lịch sử phiếu đã đóng gần đây (${historyList.size()})</h2>
    <c:choose>
        <c:when test="${empty historyList}">
            <p class="muted">Chưa có lịch sử.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Mã phiếu</th>
                        <th>Bạn đọc</th>
                        <th>Tên sách</th>
                        <th>Mã vạch</th>
                        <th>Ngày mượn</th>
                        <th>Ngày trả / đóng</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${historyList}">
                        <tr>
                            <td>#${b.borrowId}</td>
                            <td><c:out value="${b.userFullName}"/> (<c:out value="${b.userPhone}"/>)</td>
                            <td><c:out value="${b.bookTitle}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty b.barcode}"><code><c:out value="${b.barcode}"/></code></c:when>
                                    <c:otherwise><span class="muted">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${b.borrowDate != null}">
                                    <fmt:formatDate value="${b.borrowDate}" pattern="dd/MM/yyyy"/>
                                </c:if>
                            </td>
                            <td>
                                <c:if test="${b.returnDate != null}">
                                    <fmt:formatDate value="${b.returnDate}" pattern="dd/MM/yyyy"/>
                                </c:if>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.status == 'RETURNED'}"><span class="badge badge-green">Đã trả</span></c:when>
                                    <c:when test="${b.status == 'REJECTED'}"><span class="badge badge-red">Bị từ chối</span></c:when>
                                    <c:when test="${b.status == 'CANCELLED'}"><span class="badge badge-gray">Đã hủy</span></c:when>
                                    <c:when test="${b.status == 'LOST'}"><span class="badge badge-red">Mất sách</span></c:when>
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

