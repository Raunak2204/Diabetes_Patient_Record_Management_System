<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${empty pageTitle ? 'DPRMS' : pageTitle}" /> - Diabetes Clinic EHR</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark navbar-dprms">
    <div class="container">
        <a class="navbar-brand" href="${pageContext.request.contextPath}/patients">
            DPRMS Clinic EHR
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#dprmsNavbar"
                aria-controls="dprmsNavbar" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="dprmsNavbar">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link ${activeNav == 'patients' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/patients">Patients</a>
                </li>
                <c:if test="${sessionScope.role == 'Doctor'}">
                    <li class="nav-item">
                        <a class="nav-link ${activeNav == 'addPatient' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/patients/add">Add Patient</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link ${activeNav == 'archived' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/patients/archived">Archived</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link ${activeNav == 'audit' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/audit">Audit Log</a>
                    </li>
                </c:if>
                <c:if test="${sessionScope.role == 'Nurse'}">
                    <li class="nav-item">
                        <a class="nav-link ${activeNav == 'addReading' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/readings/add">Add Reading</a>
                    </li>
                </c:if>
            </ul>

            <div class="d-flex align-items-center gap-3">
                <span class="text-light small">
                    Signed in as <strong><c:out value="${sessionScope.username}" /></strong>
                    <c:choose>
                        <c:when test="${sessionScope.role == 'Doctor'}">
                            <span class="badge badge-doctor ms-1"><c:out value="${sessionScope.role}" /></span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-nurse ms-1"><c:out value="${sessionScope.role}" /></span>
                        </c:otherwise>
                    </c:choose>
                </span>
                <a class="btn btn-outline-light btn-sm"
                   href="${pageContext.request.contextPath}/logout">Logout</a>
            </div>
        </div>
    </div>
</nav>

<main class="main-content py-4">
    <div class="container">
        <c:if test="${not empty sessionScope.flashSuccess}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <c:out value="${sessionScope.flashSuccess}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
            <c:remove var="flashSuccess" scope="session" />
        </c:if>
        <c:if test="${not empty sessionScope.flashError}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <c:out value="${sessionScope.flashError}" />
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
            <c:remove var="flashError" scope="session" />
        </c:if>
