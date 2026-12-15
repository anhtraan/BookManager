<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pickerId" value="${not empty param.pickerId ? param.pickerId : 'bookPicker'}"/>
<c:set var="searchId" value="${not empty param.searchId ? param.searchId : 'bookPickerSearch'}"/>
<c:set var="countId" value="${not empty param.countId ? param.countId : 'bookPickerCount'}"/>
<c:set var="checkActive" value="${param.checkActive == 'true'}"/>
<c:set var="isAdminView" value="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'ADMIN'}"/>

<div class="borrow-picker-toolbar">
    <div class="form-group" style="flex: 1; min-width: 220px; margin-bottom: 0;">
        <label for="${searchId}">Tìm nhanh sách trong kho</label>
        <input type="text" id="${searchId}" placeholder="Nhập tên sách, tác giả hoặc thể loại..."
               oninput="filterPickerRows('${searchId}', '${pickerId}')">
    </div>
    <div class="picker-selected-badge">
        Đã chọn: <strong id="${countId}">0</strong> cuốn
    </div>
</div>

<div class="borrow-table-scroll">
    <table class="responsive-table borrow-picker-table" id="${pickerId}">
        <thead>
            <tr>
                <th style="width: 64px; text-align: center;">Chọn</th>
                <th style="width: 72px;">Ảnh bìa</th>
                <th>Tên sách</th>
                <th>Tác giả</th>
                <th>Thể loại</th>
                <c:choose>
                    <c:when test="${isAdminView}">
                        <th style="width: 90px;">Số lượng</th>
                        <th style="width: 90px;">Đã mượn</th>
                    </c:when>
                    <c:otherwise>
                        <th style="width: 150px;">Kho sách</th>
                    </c:otherwise>
                </c:choose>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="bk" items="${books}">
                <c:set var="alreadyActive" value="${checkActive && activeBookIds != null && activeBookIds.contains(bk.bookId)}"/>
                <c:set var="disabledItem" value="${bk.outOfStock || alreadyActive}"/>
                <tr class="picker-row <c:if test='${disabledItem}'>picker-row-disabled</c:if>"
                    data-search="<c:out value='${bk.title} ${bk.author} ${bk.categoryName}'/>"
                    <c:if test="${isAdminView && bk.outOfStock && bk.availableCopies > 0}">title="Các cuốn còn trong kho đã được giữ cho ${bk.pendingCopies} phiếu chờ duyệt"</c:if>>
                    <td data-label="Chọn" style="text-align: center;">
                        <input type="checkbox" name="bookIds" value="${bk.bookId}"
                               onchange="updatePickerCount('${pickerId}', '${countId}')"
                               <c:if test="${disabledItem}">disabled</c:if>>
                    </td>
                    <td data-label="Ảnh bìa">
                        <c:choose>
                            <c:when test="${not empty bk.imageUrl}">
                                <c:set var="coverSrc" value="${bk.externalImage ? bk.imageUrl : pageContext.request.contextPath.concat('/').concat(bk.imageUrl)}"/>
                                <img class="book-cover book-cover-sm" src="<c:out value='${coverSrc}'/>" alt="<c:out value='${bk.title}'/>" loading="lazy"
                                     onerror="this.outerHTML='&lt;div class=&quot;book-cover book-cover-sm book-cover-empty&quot;&gt;Không có&lt;/div&gt;'">
                            </c:when>
                            <c:otherwise>
                                <div class="book-cover book-cover-sm book-cover-empty">Chưa có</div>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td data-label="Tên sách">
                        <strong><c:out value="${bk.title}"/></strong>
                    </td>
                    <td data-label="Tác giả">
                        <c:out value="${bk.author}"/>
                    </td>
                    <td data-label="Thể loại">
                        <span class="badge badge-blue"><c:out value="${bk.categoryName}"/></span>
                    </td>
                    <c:if test="${isAdminView}">
                    <td data-label="Số lượng">${bk.availableCopies}</td>
                    <td data-label="Đã mượn">${bk.borrowedCopies}</td>
                    </c:if>
                    <c:if test="${not isAdminView}">
                    <td data-label="Kho sách">
                        <c:choose>
                            <c:when test="${alreadyActive}">
                                <span class="badge badge-blue">Đang mượn / chờ</span>
                            </c:when>
                            <c:when test="${bk.remainingCopies > 0}">
                                <span class="badge badge-green">Còn ${bk.remainingCopies} cuốn</span>
                                <c:if test="${bk.pendingCopies > 0}">
                                    <div class="stock-note">(${bk.pendingCopies} chờ duyệt)</div>
                                </c:if>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-red">Đã hết</span>
                                <c:if test="${bk.pendingCopies > 0}">
                                    <div class="stock-note">(${bk.pendingCopies} chờ duyệt)</div>
                                </c:if>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    </c:if>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</div>

<script>
    if (typeof window.filterPickerRows !== 'function') {
        window.filterPickerRows = function (inputId, tableId) {
            var q = (document.getElementById(inputId).value || '').toLowerCase().trim();
            var rows = document.getElementById(tableId).querySelectorAll('tbody tr.picker-row');
            rows.forEach(function (row) {
                var text = (row.getAttribute('data-search') || '').toLowerCase();
                row.style.display = text.indexOf(q) !== -1 ? '' : 'none';
            });
        };
    }
    if (!window.pickerCoverPreviewReady
            && window.matchMedia('(hover: hover) and (pointer: fine) and (min-width: 769px)').matches) {
        window.pickerCoverPreviewReady = true;
        var preview = document.createElement('img');
        preview.className = 'cover-preview-float';
        preview.alt = '';
        document.body.appendChild(preview);

        document.addEventListener('mouseover', function (e) {
            var img = e.target.closest && e.target.closest('.borrow-picker-table img.book-cover');
            if (!img) {
                return;
            }
            preview.src = img.src;
            var r = img.getBoundingClientRect();
            var w = 192, h = 280, gap = 12;
            var left = r.right + gap;
            if (left + w > window.innerWidth - 8) {
                left = Math.max(8, r.left - gap - w);
            }
            var top = r.top + r.height / 2 - h / 2;
            top = Math.min(Math.max(8, top), window.innerHeight - h - 8);
            preview.style.left = left + 'px';
            preview.style.top = top + 'px';
            preview.style.display = 'block';
        });
        document.addEventListener('mouseout', function (e) {
            if (e.target.closest && e.target.closest('.borrow-picker-table img.book-cover')) {
                preview.style.display = 'none';
            }
        });
        document.addEventListener('scroll', function () {
            preview.style.display = 'none';
        }, true);
    }
    if (typeof window.updatePickerCount !== 'function') {
        window.updatePickerCount = function (tableId, countId) {
            var checked = document.getElementById(tableId).querySelectorAll('input[type="checkbox"][name="bookIds"]:checked').length;
            document.getElementById(countId).textContent = checked;
        };
    }
</script>
