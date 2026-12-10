<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Archived Patients" scope="request" />
<c:set var="activeNav" value="archived" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-4">
    <div>
        <h2 class="h4 mb-1">Archived Patient Records</h2>
        <p class="text-muted mb-0 small">
            Patient records are never deleted. Archived records remain searchable and their full medical history stays accessible.
        </p>
    </div>
    <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary btn-sm">
        &larr; Back to All Patients
    </a>
</div>

<div class="card card-clinic">
    <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
        <span>Archived Records</span>
        <span class="badge bg-light text-dark"><c:out value="${archivedPatients.size()}" /> archived</span>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Diabetes Type</th>
                    <th>Status</th>
                    <th>Archived By</th>
                    <th>Archived On</th>
                    <th class="text-end">History</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty archivedPatients}">
                        <tr>
                            <td colspan="7" class="text-center text-muted py-4">
                                No archived patient records found.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="p" items="${archivedPatients}">
                            <tr>
                                <td class="fw-semibold">#<c:out value="${p.id}" /></td>
                                <td class="fw-semibold"><c:out value="${p.name}" /></td>
                                <td><c:out value="${p.diabetesType}" /></td>
                                <td><span class="badge badge-archived"><c:out value="${p.status}" /></span></td>
                                <td><c:out value="${empty p.archivedByUsername ? '—' : p.archivedByUsername}" /></td>
                                <td><c:out value="${p.formattedArchivedOn}" /></td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/patients/view?id=${p.id}"
                                       class="btn btn-outline-primary btn-sm">View History</a>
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
