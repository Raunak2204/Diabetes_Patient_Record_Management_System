<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Staff Login - Diabetes Patient Record Management System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
<div class="login-wrapper">
    <div class="card login-card">
        <div class="login-brand-bar">
            <h4 class="mb-1">DPRMS Clinic EHR</h4>
            <p class="mb-0 small text-white-50">Diabetes Patient Record Management System</p>
        </div>
        <div class="card-body p-4">
            <h5 class="card-title mb-3 text-center">Clinic Staff Sign In</h5>

            <c:if test="${not empty error}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${error}" />
                </div>
            </c:if>

            <c:if test="${param.loggedOut == 'true'}">
                <div class="alert alert-success" role="alert">
                    You have been logged out safely.
                </div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <input type="text" class="form-control" id="username" name="username"
                           value="<c:out value='${username}' />" required autofocus
                           placeholder="Enter clinic username">
                </div>
                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" class="form-control" id="password" name="password"
                           required placeholder="Enter password">
                </div>
                <div class="d-grid">
                    <button type="submit" class="btn btn-success btn-lg">Sign In</button>
                </div>
            </form>
        </div>
        <div class="card-footer bg-light text-muted text-center small py-2">
            Authorized Doctor and Nurse access only. All activity is audited.
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
