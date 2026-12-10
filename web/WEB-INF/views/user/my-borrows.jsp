<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Sách của tôi - Thư viện"/>
</jsp:include>

<h1 class="page-title">Sách đang mượn &amp; Yêu cầu của tôi</h1>

<!-- U5: Cảnh báo đến hạn -->
<c:if test="${overdueCount > 0 || dueTodayCount > 0 || dueSoonCount > 0}">
    <div class="alert alert-warning">
        <strong>Cảnh báo hạn trả sách:</strong>
        <ul style="margin: 6px 0 0 20px;">
            <c:if test="${overdueCount > 0}">
                <li>Bạn có <strong>${overdueCount}</strong> cuốn <strong>đã quá hạn</strong>. Vui lòng trả sách cho thư viện sớm nhất có thể (sách quá hạn không thể gia hạn).</li>
            </c:if>
            <c:if test="${dueTodayCount > 0}">
                <li>Bạn có <strong>${dueTodayCount}</strong> cuốn <strong>đến hạn cuối hôm nay</strong>. Bạn có thể bấm nút <em>Gia hạn (+7 ngày)</em> ngay hôm nay!</li>
            </c:if>
            <c:if test="${dueSoonCount > 0}">
                <li>Bạn có <strong>${dueSoonCount}</strong> cuốn <strong>sắp đến hạn</strong> (còn 1&ndash;2 ngày).</li>
            </c:if>
        </ul>
    </div>
</c:if>

<div class="alert alert-info">
    Hạn mức mượn hiện tại: <strong>${activeQuota} / 5</strong> cuốn (gồm <strong>${borrowingList.size()}</strong> đang mượn và <strong>${pendingList.size()}</strong> chờ duyệt).
    <a href="${pageContext.request.contextPath}/books" style="margin-left: 10px; font-weight: 600;">+ Tìm &amp; mượn thêm sách</a>
</div>

<!-- U4 & U6: Sách đang mượn -->
<div class="card">
    <h2>Sách đang mượn (${borrowingList.size()})</h2>
    <c:choose>
        <c:when test="${empty borrowingList}">
            <p class="muted">Hiện bạn không có cuốn sách nào đang mượn.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Tên sách</th>
                        <th>Mã vạch</th>
                        <th>Ngày mượn</th>
                        <th>Hạn trả</th>
                        <th>Đã gia hạn</th>
                        <th>Tình trạng</th>
                        <th>Gia hạn</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${borrowingList}">
                        <tr>
                            <td>
                                <strong><c:out value="${b.bookTitle}"/></strong><br>
                                <span class="muted"><c:out value="${b.bookAuthor}"/></span>
                            </td>
                            <td><code><c:out value="${b.barcode}"/></code></td>
                            <td><fmt:formatDate value="${b.borrowDate}" pattern="dd/MM/yyyy"/></td>
                            <td><strong><fmt:formatDate value="${b.dueDate}" pattern="dd/MM/yyyy"/></strong></td>
                            <td>${b.renewCount} lần</td>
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
                                        <span class="badge badge-green">Đang mượn (còn ${b.daysRemaining} ngày)</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.canRenew}">
                                        <form method="post" action="${pageContext.request.contextPath}/user/renew">
                                            <input type="hidden" name="borrowId" value="${b.borrowId}">
                                            <button type="submit" class="btn btn-sm btn-primary">Gia hạn (+7 ngày)</button>
                                        </form>
                                    </c:when>
                                    <c:when test="${b.overdue}">
                                        <span class="muted">Quá hạn (không thể gia hạn)</span>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="button" class="btn btn-sm btn-secondary" disabled title="Chỉ gia hạn được vào đúng ngày cuối hạn trả">
                                            Chờ đến ngày cuối
                                        </button>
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

<!-- U3: Yêu cầu đang chờ duyệt -->
<div class="card">
    <h2>Yêu cầu đang chờ duyệt (${pendingList.size()})</h2>
    <c:choose>
        <c:when test="${empty pendingList}">
            <p class="muted">Không có yêu cầu nào đang chờ duyệt.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Mã phiếu</th>
                        <th>Tên sách</th>
                        <th>Ngày gửi yêu cầu</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${pendingList}">
                        <tr>
                            <td>#${b.borrowId}</td>
                            <td><strong><c:out value="${b.bookTitle}"/></strong></td>
                            <td><fmt:formatDate value="${b.requestDate}" pattern="dd/MM/yyyy"/></td>
                            <td><span class="badge badge-yellow">Chờ duyệt</span></td>
                            <td>
                                <form method="post" action="${pageContext.request.contextPath}/user/cancel"
                                      onsubmit="return confirm('Hủy yêu cầu mượn sách này?');">
                                    <input type="hidden" name="borrowId" value="${b.borrowId}">
                                    <button type="submit" class="btn btn-sm btn-danger">Hủy yêu cầu</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</div>

<!-- Lịch sử mượn -->
<div class="card">
    <h2>Lịch sử mượn sách (${historyList.size()})</h2>
    <c:choose>
        <c:when test="${empty historyList}">
            <p class="muted">Chưa có lịch sử mượn trả nào.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                    <tr>
                        <th>Mã phiếu</th>
                        <th>Tên sách</th>
                        <th>Mã vạch</th>
                        <th>Ngày gửi</th>
                        <th>Ngày mượn</th>
                        <th>Ngày trả / đóng</th>
                        <th>Trạng thái</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="b" items="${historyList}">
                        <tr>
                            <td>#${b.borrowId}</td>
                            <td><c:out value="${b.bookTitle}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty b.barcode}"><code><c:out value="${b.barcode}"/></code></c:when>
                                    <c:otherwise><span class="muted">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td><fmt:formatDate value="${b.requestDate}" pattern="dd/MM/yyyy"/></td>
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

