<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Patients" scope="request" />
<c:set var="activeNav" value="patients" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-4">
    <div>
        <h2 class="h4 mb-1">Patient Directory</h2>
        <p class="text-muted mb-0 small">
            <c:choose>
                <c:when test="${sessionScope.role == 'Doctor'}">
                    Search clinic records by patient ID or name. Archived records remain searchable.
                </c:when>
                <c:otherwise>
                    Search active clinic records by patient ID or name.
                </c:otherwise>
            </c:choose>
        </p>
    </div>
    <c:if test="${sessionScope.role == 'Doctor'}">
        <a href="${pageContext.request.contextPath}/patients/add" class="btn btn-success">
            + Add Patient
        </a>
    </c:if>
</div>

<div class="card card-clinic mb-4">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/patients" class="row g-3 align-items-end">
            <div class="${sessionScope.role == 'Doctor' ? 'col-md-6' : 'col-md-9'}">
                <label for="searchQuery" class="form-label">Search by Name or Patient ID</label>
                <input type="text" class="form-control" id="searchQuery" name="q"
                       value="<c:out value='${query}' />"
                       placeholder="e.g., 101 or Aarav">
            </div>
            <c:if test="${sessionScope.role == 'Doctor'}">
                <div class="col-md-3">
                    <label for="statusFilter" class="form-label">Record Status</label>
                    <select class="form-select" id="statusFilter" name="status">
                        <option value="ALL" ${status == 'ALL' ? 'selected' : ''}>All (Active &amp; Archived)</option>
                        <option value="ACTIVE" ${status == 'ACTIVE' ? 'selected' : ''}>Active Only</option>
                        <option value="ARCHIVED" ${status == 'ARCHIVED' ? 'selected' : ''}>Archived Only</option>
                    </select>
                </div>
            </c:if>
            <div class="col-md-3 d-flex gap-2">
                <button type="submit" class="btn btn-navy flex-grow-1">Search</button>
                <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary">Reset</a>
            </div>
        </form>
    </div>
</div>

<div class="card card-clinic">
    <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
        <span>Patient Records</span>
        <span class="badge bg-light text-dark"><c:out value="${patients.size()}" /> found</span>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Age / Gender</th>
                    <th>Phone</th>
                    <th>Diabetes Type</th>
                    <th>Status</th>
                    <th class="text-end">Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty patients}">
                        <tr>
                            <td colspan="7" class="text-center text-muted py-4">
                                No matching patient records found.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="p" items="${patients}">
                            <tr>
                                <td class="fw-semibold">#<c:out value="${p.id}" /></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/patients/view?id=${p.id}"
                                       class="text-decoration-none fw-semibold">
                                        <c:out value="${p.name}" />
                                    </a>
                                </td>
                                <td><c:out value="${p.age}" /> yrs / <c:out value="${p.gender}" /></td>
                                <td><c:out value="${p.phone}" /></td>
                                <td><c:out value="${p.diabetesType}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${p.archived}">
                                            <span class="badge badge-archived">ARCHIVED</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-active">ACTIVE</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <div class="btn-group btn-group-sm" role="group">
                                        <a href="${pageContext.request.contextPath}/patients/view?id=${p.id}"
                                           class="btn btn-outline-primary">View</a>
                                        <c:if test="${not p.archived}">
                                            <a href="${pageContext.request.contextPath}/readings/add?patientId=${p.id}"
                                               class="btn btn-outline-success">Add Reading</a>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/readings/graph?patientId=${p.id}"
                                           class="btn btn-outline-secondary">Graph</a>
                                        <c:if test="${sessionScope.role == 'Doctor' && not p.archived}">
                                            <a href="${pageContext.request.contextPath}/patients/edit?id=${p.id}"
                                               class="btn btn-outline-dark">Edit</a>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
