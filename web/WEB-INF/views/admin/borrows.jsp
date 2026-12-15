<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Duyệt &amp; Theo dõi mượn trả - Admin"/>
</jsp:include>

<h1 class="page-title">Quản lý mượn trả sách</h1>

<!-- Tạo đơn mượn mới -->
<div class="card">
    <h2>Tạo đơn mượn mới</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/borrows">
        <input type="hidden" name="action" value="create">
        <input type="hidden" name="filter" value="${filter}">

        <div class="form-group" style="margin-bottom: 12px;">
            <label for="readerSelect">Bạn đọc</label>
            <select id="readerSelect" name="userId" required>
                <option value="">-- Chọn bạn đọc --</option>
                <c:forEach var="r" items="${readers}">
                    <option value="${r.userId}" <c:if test="${r.activeBorrows >= 5}">disabled</c:if>>
                        <c:out value="${r.fullName}"/> (<c:out value="${r.phoneNumber}"/>) - Đang giữ ${r.activeBorrows}/5
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="borrow-mode-group">
            <label class="borrow-mode-option">
                <input type="radio" name="mode" value="immediate" checked>
                Cho mượn ngay (trừ kho &amp; hạn trả +7 ngày)
            </label>
            <label class="borrow-mode-option">
                <input type="radio" name="mode" value="pending">
                Tạo đơn chờ duyệt
            </label>
        </div>

        <jsp:include page="/WEB-INF/views/common/book-picker.jsp">
            <jsp:param name="pickerId" value="adminBookTable"/>
            <jsp:param name="searchId" value="adminBookSearch"/>
            <jsp:param name="countId" value="adminSelectedCount"/>
            <jsp:param name="checkActive" value="false"/>
        </jsp:include>

        <button type="submit" class="btn btn-success" style="margin-top: 12px;">Tạo đơn mượn</button>
    </form>
</div>

<!-- A3: Duyệt yêu cầu mượn -->
<div class="card">
    <h2>Yêu cầu chờ duyệt (${pendingList.size()})</h2>
    <c:choose>
        <c:when test="${empty pendingList}">
            <p class="muted">Không có yêu cầu mượn nào đang chờ duyệt.</p>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
            <table class="responsive-table">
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
                            <td data-label="Mã phiếu">#${b.borrowId}</td>
                            <td data-label="Bạn đọc"><strong><c:out value="${b.userFullName}"/></strong></td>
                            <td data-label="Số điện thoại"><c:out value="${b.userPhone}"/></td>
                            <td data-label="Tựa sách"><c:out value="${b.bookTitle}"/></td>
                            <td data-label="Ngày gửi"><fmt:formatDate value="${b.requestDate}" pattern="dd/MM/yyyy"/></td>
                            <td data-label="Cuốn rảnh">
                                <c:choose>
                                    <c:when test="${b.bookAvailableCopies > 0}">
                                        <span class="badge badge-green">${b.bookAvailableCopies} rảnh</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-red">0 rảnh</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="actions-cell" data-label="Thao tác">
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
            </div>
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
            <div class="table-responsive">
            <table class="responsive-table">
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
                            <td data-label="Mã phiếu">#${b.borrowId}</td>
                            <td class="cell-stack" data-label="Bạn đọc">
                                <strong><c:out value="${b.userFullName}"/></strong>
                                <span class="muted"><c:out value="${b.userPhone}"/></span>
                            </td>
                            <td data-label="Tên sách"><c:out value="${b.bookTitle}"/></td>
                            <td data-label="Mã vạch"><code><c:out value="${b.barcode}"/></code></td>
                            <td data-label="Ngày mượn"><fmt:formatDate value="${b.borrowDate}" pattern="dd/MM/yyyy"/></td>
                            <td data-label="Hạn trả"><strong><fmt:formatDate value="${b.dueDate}" pattern="dd/MM/yyyy"/></strong></td>
                            <td data-label="Gia hạn">${b.renewCount}</td>
                            <td data-label="Tình trạng">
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
                            <td class="actions-cell" data-label="Ghi nhận">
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
            </div>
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
            <div class="table-responsive">
            <table class="responsive-table">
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
                            <td data-label="Mã phiếu">#${b.borrowId}</td>
                            <td data-label="Bạn đọc"><c:out value="${b.userFullName}"/> (<c:out value="${b.userPhone}"/>)</td>
                            <td data-label="Tên sách"><c:out value="${b.bookTitle}"/></td>
                            <td data-label="Mã vạch">
                                <c:choose>
                                    <c:when test="${not empty b.barcode}"><code><c:out value="${b.barcode}"/></code></c:when>
                                    <c:otherwise><span class="muted">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td data-label="Ngày mượn">
                                <c:choose>
                                    <c:when test="${b.borrowDate != null}"><fmt:formatDate value="${b.borrowDate}" pattern="dd/MM/yyyy"/></c:when>
                                    <c:otherwise><span class="muted">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td data-label="Ngày trả / đóng">
                                <c:choose>
                                    <c:when test="${b.returnDate != null}"><fmt:formatDate value="${b.returnDate}" pattern="dd/MM/yyyy"/></c:when>
                                    <c:otherwise><span class="muted">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td data-label="Trạng thái">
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
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

