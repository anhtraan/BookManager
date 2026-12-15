<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${param.pageTitle != null ? param.pageTitle : 'Quản Lý Thư Viện'}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=20261215">
</head>
<body>
<nav class="navbar">
    <div class="navbar-inner">
        <div class="navbar-top">
            <a class="brand" href="${pageContext.request.contextPath}/${sessionScope.currentUser != null ? 'books' : 'login'}">Thư Viện Sách</a>
            <button type="button" class="nav-toggle" id="navToggle"
                    aria-label="Mở menu điều hướng" aria-expanded="false" aria-controls="navLinks">
                <span></span>
                <span></span>
                <span></span>
            </button>
        </div>
        <div class="nav-links" id="navLinks">
            <c:if test="${sessionScope.currentUser != null}">
                <a href="${pageContext.request.contextPath}/books">Tìm kiếm sách</a>
            </c:if>

            <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'USER'}">
                <a href="${pageContext.request.contextPath}/user/borrows">Sách của tôi</a>
            </c:if>

            <c:if test="${sessionScope.currentUser != null && sessionScope.currentUser.role == 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/admin/borrows">Duyệt &amp; Theo dõi mượn</a>
                <a href="${pageContext.request.contextPath}/admin/books">Quản lý sách</a>
                <a href="${pageContext.request.contextPath}/admin/categories">Thể loại</a>
                <a href="${pageContext.request.contextPath}/admin/users">Người dùng</a>
            </c:if>

            <c:choose>
                <c:when test="${sessionScope.currentUser == null}">
                    <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/register">Đăng ký</a>
                </c:when>
                <c:otherwise>
                    <span class="user-pill">
                        <c:out value="${sessionScope.currentUser.fullName}"/>
                        (${sessionScope.currentUser.role})
                    </span>
                    <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</nav>

<main class="container">
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success">
            <c:out value="${sessionScope.flashSuccess}"/>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-error">
            <c:out value="${sessionScope.flashError}"/>
        </div>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <c:if test="${not empty requestScope.error}">
        <div class="alert alert-error">
            <c:out value="${requestScope.error}"/>
        </div>
    </c:if>

