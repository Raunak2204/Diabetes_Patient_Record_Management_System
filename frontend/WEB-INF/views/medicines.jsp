<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Medicines & Allergies" scope="request" />
<c:set var="activeNav" value="patients" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-3">
    <div>
        <a href="${pageContext.request.contextPath}/patients/view?id=${patient.id}" class="text-decoration-none small">
            &larr; Back to <c:out value="${patient.name}" /> (#<c:out value="${patient.id}" />)
        </a>
        <h2 class="h4 mt-1 mb-0">Medicines, Allergies &amp; Clinical Notes</h2>
    </div>
    <span class="badge bg-primary-subtle text-primary-emphasis border border-primary-subtle fs-6">
        <c:out value="${patient.diabetesType}" />
    </span>
</div>

<c:if test="${patient.archived}">
    <div class="alert alert-secondary" role="alert">
        <strong>Archived Record:</strong> This patient record is read-only. New medicines and clinical edits are disabled.
    </div>
</c:if>

<c:if test="${not empty error}">
    <div class="alert alert-danger" role="alert">
        <c:out value="${error}" />
    </div>
</c:if>

<div class="row g-4">
    <!-- Left column: Prescribed Medicines list + Add Medicine form -->
    <div class="col-lg-7">
        <div class="card card-clinic mb-4">
            <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
                <span>Prescribed Medicines</span>
                <span class="badge bg-light text-dark"><c:out value="${medicines.size()}" /> active</span>
            </div>
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0">
                    <thead class="table-light">
                        <tr>
                            <th>Medicine Name</th>
                            <th>Dose</th>
                            <th>Start Date</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty medicines}">
                                <tr>
                                    <td colspan="3" class="text-center text-muted py-4">
                                        No medicines prescribed yet.
                                    </td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="m" items="${medicines}">
                                    <tr>
                                        <td class="fw-semibold"><c:out value="${m.name}" /></td>
                                        <td><c:out value="${m.dose}" /></td>
                                        <td><c:out value="${m.formattedStartDate}" /></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${not patient.archived}">
            <div class="card card-clinic">
                <div class="card-header card-header-navy">Add New Medicine</div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/medicines">
                        <input type="hidden" name="patientId" value="<c:out value='${patient.id}' />">
                        <input type="hidden" name="formAction" value="addMedicine">

                        <div class="row g-3 mb-3">
                            <div class="col-md-5">
                                <label for="medName" class="form-label">Medicine Name <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="medName" name="name" maxlength="100" required
                                       value="<c:out value='${medNameVal}' />" placeholder="e.g., Metformin">
                            </div>
                            <div class="col-md-4">
                                <label for="medDose" class="form-label">Dose <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="medDose" name="dose" maxlength="100" required
                                       value="<c:out value='${medDoseVal}' />" placeholder="e.g., 500mg twice daily">
                            </div>
                            <div class="col-md-3">
                                <label for="startDate" class="form-label">Start Date <span class="text-danger">*</span></label>
                                <input type="date" class="form-control" id="startDate" name="startDate" required
                                       value="<c:out value='${todayDate}' />">
                            </div>
                        </div>

                        <div class="d-flex justify-content-end">
                            <button type="submit" class="btn btn-success">Add Medicine</button>
                        </div>
                    </form>
                </div>
            </div>
        </c:if>
    </div>

    <!-- Right column: Allergies & Doctor's Notes -->
    <div class="col-lg-5">
        <div class="card card-clinic">
            <div class="card-header card-header-navy">Allergies &amp; Doctor's Notes</div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${patient.archived}">
                        <div class="mb-3">
                            <h6 class="text-muted text-uppercase small mb-1">Known Allergies</h6>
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
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/medicines">
                            <input type="hidden" name="patientId" value="<c:out value='${patient.id}' />">
                            <input type="hidden" name="formAction" value="updateClinical">

                            <div class="mb-3">
                                <label for="allergies" class="form-label">Known Allergies</label>
                                <textarea class="form-control" id="allergies" name="allergies" rows="3"
                                          placeholder="e.g., Sulfa drugs, Penicillin (leave blank if none)"><c:out value="${patient.allergies}" /></textarea>
                            </div>

                            <div class="mb-4">
                                <label for="doctorNotes" class="form-label">Doctor's Notes</label>
                                <textarea class="form-control" id="doctorNotes" name="doctorNotes" rows="5"
                                          placeholder="Clinical observations, diet advice, follow-up instructions..."><c:out value="${patient.doctorNotes}" /></textarea>
                            </div>

                            <div class="d-grid">
                                <button type="submit" class="btn btn-navy">Save Allergies &amp; Notes</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
