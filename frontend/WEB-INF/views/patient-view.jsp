<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Patient Profile" scope="request" />
<c:set var="activeNav" value="patients" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-3">
    <div>
        <a href="${pageContext.request.contextPath}/patients" class="text-decoration-none small">
            &larr; Back to Patient Directory
        </a>
        <h2 class="h4 mt-1 mb-0">
            <c:out value="${patient.name}" />
            <span class="text-muted fw-normal fs-6">#<c:out value="${patient.id}" /></span>
            <c:choose>
                <c:when test="${patient.archived}">
                    <span class="badge badge-archived ms-2">ARCHIVED</span>
                </c:when>
                <c:otherwise>
                    <span class="badge badge-active ms-2">ACTIVE</span>
                </c:otherwise>
            </c:choose>
        </h2>
    </div>

    <div class="d-flex flex-wrap gap-2">
        <c:if test="${not patient.archived}">
            <a href="${pageContext.request.contextPath}/readings/add?patientId=${patient.id}"
               class="btn btn-success btn-sm">Add Reading</a>
        </c:if>
        <a href="${pageContext.request.contextPath}/readings/graph?patientId=${patient.id}"
           class="btn btn-navy btn-sm">View Graph</a>

        <c:if test="${sessionScope.role == 'Doctor'}">
            <c:if test="${not patient.archived}">
                <a href="${pageContext.request.contextPath}/patients/edit?id=${patient.id}"
                   class="btn btn-outline-primary btn-sm">Edit</a>
            </c:if>
            <a href="${pageContext.request.contextPath}/medicines?patientId=${patient.id}"
               class="btn btn-outline-dark btn-sm">Medicines and Allergies</a>
            <c:if test="${not patient.archived}">
                <button type="button" class="btn btn-outline-danger btn-sm"
                        data-bs-toggle="modal" data-bs-target="#archiveConfirmModal">
                    Archive Patient
                </button>
            </c:if>
        </c:if>
    </div>
</div>

<c:if test="${patient.archived}">
    <div class="alert alert-secondary" role="alert">
        <strong>Archived Record:</strong>
        Archived by <c:out value="${empty patient.archivedByUsername ? 'Doctor' : patient.archivedByUsername}" />
        on <c:out value="${patient.formattedArchivedOn}" />.
        Record remains preserved and searchable.
    </div>
</c:if>

<div class="row g-4 mb-4">
    <div class="col-lg-6">
        <div class="card card-clinic h-100">
            <div class="card-header card-header-navy">Patient Details</div>
            <div class="card-body">
                <dl class="row mb-0">
                    <dt class="col-sm-4 text-muted">Patient ID</dt>
                    <dd class="col-sm-8 fw-semibold">#<c:out value="${patient.id}" /></dd>

                    <dt class="col-sm-4 text-muted">Full Name</dt>
                    <dd class="col-sm-8"><c:out value="${patient.name}" /></dd>

                    <dt class="col-sm-4 text-muted">Age / Gender</dt>
                    <dd class="col-sm-8"><c:out value="${patient.age}" /> years / <c:out value="${patient.gender}" /></dd>

                    <dt class="col-sm-4 text-muted">Phone</dt>
                    <dd class="col-sm-8"><c:out value="${patient.phone}" /></dd>

                    <dt class="col-sm-4 text-muted">Diabetes Type</dt>
                    <dd class="col-sm-8"><span class="badge bg-primary-subtle text-primary-emphasis border border-primary-subtle"><c:out value="${patient.diabetesType}" /></span></dd>

                    <dt class="col-sm-4 text-muted">Latest HbA1c</dt>
                    <dd class="col-sm-8 fw-semibold">
                        <c:choose>
                            <c:when test="${not empty latestHba1c}">
                                <c:out value="${latestHba1c}" />%
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted fw-normal">Not recorded</span>
                            </c:otherwise>
                        </c:choose>
                    </dd>
                </dl>
            </div>
        </div>
    </div>

    <div class="col-lg-6">
        <div class="card card-clinic h-100">
            <div class="card-header card-header-navy">Allergies &amp; Clinical Notes</div>
            <div class="card-body">
                <div class="mb-3">
                    <h6 class="text-muted text-uppercase small mb-1">Allergies</h6>
                    <p class="mb-0">
                        <c:choose>
                            <c:when test="${not empty patient.allergies}">
                                <span class="text-danger fw-semibold"><c:out value="${patient.allergies}" /></span>
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted">No known allergies recorded.</span>
                            </c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <hr>
                <div>
                    <h6 class="text-muted text-uppercase small mb-1">Doctor's Notes</h6>
                    <p class="mb-0">
                        <c:choose>
                            <c:when test="${not empty patient.doctorNotes}">
                                <c:out value="${patient.doctorNotes}" />
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted">No clinical notes recorded.</span>
                            </c:otherwise>
                        </c:choose>
                    </p>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="card card-clinic">
    <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
        <span>Last 5 Blood Sugar Readings</span>
        <a href="${pageContext.request.contextPath}/readings/graph?patientId=${patient.id}"
           class="btn btn-light btn-sm">Open Trend Graph</a>
    </div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>Date &amp; Time</th>
                    <th>Type</th>
                    <th>Value (mg/dL)</th>
                    <th>HbA1c (%)</th>
                    <th>Status</th>
                    <th>Recorded By</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty recentReadings}">
                        <tr>
                            <td colspan="6" class="text-center text-muted py-4">
                                No blood sugar readings recorded yet.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${recentReadings}">
                            <tr>
                                <td><c:out value="${r.formattedDateTime}" /></td>
                                <td><c:out value="${r.readingType}" /></td>
                                <td class="fw-semibold ${r.abnormal ? 'text-danger' : ''}">
                                    <c:out value="${r.value}" /> mg/dL
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty r.hba1c}"><c:out value="${r.hba1c}" />%</c:when>
                                        <c:otherwise><span class="text-muted">&mdash;</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.abnormal}">
                                            <span class="badge badge-abnormal">Abnormal</span>
                                            <small class="text-danger ms-1"><c:out value="${r.classification}" /></small>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-normal">Normal</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${r.addedByUsername}" /></td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<c:if test="${sessionScope.role == 'Doctor' && not patient.archived}">
    <!-- Confirmation Modal for Archiving Patient -->
    <div class="modal fade" id="archiveConfirmModal" tabindex="-1" aria-labelledby="archiveConfirmLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header bg-danger text-white">
                    <h5 class="modal-title" id="archiveConfirmLabel">Confirm Archive Patient</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <p class="mb-2">
                        Are you sure you want to archive patient
                        <strong><c:out value="${patient.name}" /> (#<c:out value="${patient.id}" />)</strong>?
                    </p>
                    <p class="text-muted small mb-0">
                        Nothing will be deleted. The record will move to Archived status and remain searchable.
                    </p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                    <form method="post" action="${pageContext.request.contextPath}/patients/archive">
                        <input type="hidden" name="patientId" value="<c:out value='${patient.id}' />">
                        <button type="submit" class="btn btn-danger">Confirm Archive</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</c:if>

<%@ include file="fragments/footer.jsp" %>
