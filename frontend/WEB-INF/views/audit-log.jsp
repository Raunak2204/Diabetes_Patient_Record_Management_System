<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Audit Log" scope="request" />
<c:set var="activeNav" value="audit" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-4">
    <div>
        <h2 class="h4 mb-1">System Audit Log</h2>
        <p class="text-muted mb-0 small">
            Complete trail of who viewed, added, edited, or archived patient records (newest first).
        </p>
    </div>
    <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary btn-sm">
        &larr; Back to Patients
    </a>
</div>

<div class="card card-clinic mb-4">
    <div class="card-body">
        <form method="get" action="${pageContext.request.contextPath}/audit" class="row g-3 align-items-end">
            <div class="col-md-4">
                <label for="userId" class="form-label">User</label>
                <select class="form-select" id="userId" name="userId">
                    <option value="">All Users</option>
                    <c:forEach var="u" items="${users}">
                        <option value="<c:out value='${u.id}' />" ${filterUserId == u.id ? 'selected' : ''}>
                            <c:out value="${u.username}" /> (<c:out value="${u.role}" />)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label for="patientId" class="form-label">Patient ID</label>
                <input type="number" min="1" class="form-control" id="patientId" name="patientId"
                       value="<c:out value='${filterPatientId}' />" placeholder="e.g., 101">
            </div>
            <div class="col-md-3">
                <label for="action" class="form-label">Action</label>
                <select class="form-select" id="action" name="action">
                    <option value="">All Actions</option>
                    <option value="VIEW" ${filterAction == 'VIEW' ? 'selected' : ''}>VIEW</option>
                    <option value="ADD" ${filterAction == 'ADD' ? 'selected' : ''}>ADD</option>
                    <option value="EDIT" ${filterAction == 'EDIT' ? 'selected' : ''}>EDIT</option>
                    <option value="ARCHIVE" ${filterAction == 'ARCHIVE' ? 'selected' : ''}>ARCHIVE</option>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-2">
                <button type="submit" class="btn btn-navy flex-grow-1">Filter</button>
                <a href="${pageContext.request.contextPath}/audit" class="btn btn-outline-secondary">Reset</a>
            </div>
        </form>
    </div>
</div>

<div class="card card-clinic">
    <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
        <span>Audit Trail</span>
        <span class="badge bg-light text-dark"><c:out value="${entries.size()}" /> entries</span>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>Timestamp</th>
                    <th>User</th>
                    <th>Role</th>
                    <th>Patient ID</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty entries}">
                        <tr>
                            <td colspan="5" class="text-center text-muted py-4">
                                No matching audit entries found.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="e" items="${entries}">
                            <tr>
                                <td><c:out value="${e.formattedTimestamp}" /></td>
                                <td class="fw-semibold"><c:out value="${e.username}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${e.role == 'Doctor'}">
                                            <span class="badge badge-doctor"><c:out value="${e.role}" /></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-nurse"><c:out value="${e.role}" /></span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty e.patientId}">
                                            <a href="${pageContext.request.contextPath}/patients/view?id=${e.patientId}"
                                               class="text-decoration-none fw-semibold">
                                                #<c:out value="${e.patientId}" />
                                            </a>
                                            <c:if test="${not empty e.patientName}">
                                                <small class="text-muted ms-1">(<c:out value="${e.patientName}" />)</small>
                                            </c:if>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted">&mdash;</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${e.action == 'VIEW'}">
                                            <span class="badge badge-audit-view">VIEW</span>
                                        </c:when>
                                        <c:when test="${e.action == 'ADD'}">
                                            <span class="badge badge-audit-add">ADD</span>
                                        </c:when>
                                        <c:when test="${e.action == 'EDIT'}">
                                            <span class="badge badge-audit-edit">EDIT</span>
                                        </c:when>
                                        <c:when test="${e.action == 'ARCHIVE'}">
                                            <span class="badge badge-audit-archive">ARCHIVE</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary"><c:out value="${e.action}" /></span>
                                        </c:otherwise>
                                    </c:choose>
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
