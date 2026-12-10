<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Add Blood Sugar Reading" scope="request" />
<c:set var="activeNav" value="addReading" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2 class="h4 mb-0">Add Blood Sugar Reading</h2>
            <c:choose>
                <c:when test="${not empty selectedPatient}">
                    <a href="${pageContext.request.contextPath}/patients/view?id=${selectedPatient.id}"
                       class="btn btn-outline-secondary btn-sm">&larr; Back to Patient</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/patients"
                       class="btn btn-outline-secondary btn-sm">&larr; Back to Patients</a>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="card card-clinic">
            <div class="card-header card-header-navy">
                Reading Entry
            </div>
            <div class="card-body p-4">
                <c:if test="${not empty error}">
                    <div class="alert alert-danger" role="alert">
                        <c:out value="${error}" />
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/readings/add">
                    <div class="mb-3">
                        <label for="patientId" class="form-label">Patient <span class="text-danger">*</span></label>
                        <select class="form-select" id="patientId" name="patientId" required>
                            <option value="">Select patient...</option>
                            <c:if test="${not empty selectedPatient && selectedPatient.archived}">
                                <option value="<c:out value='${selectedPatient.id}' />" selected>
                                    #<c:out value="${selectedPatient.id}" /> - <c:out value="${selectedPatient.name}" /> (ARCHIVED)
                                </option>
                            </c:if>
                            <c:forEach var="p" items="${activePatients}">
                                <option value="<c:out value='${p.id}' />"
                                    ${selectedPatientId == p.id ? 'selected' : ''}>
                                    #<c:out value="${p.id}" /> - <c:out value="${p.name}" /> (<c:out value="${p.diabetesType}" />)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="value" class="form-label">Blood Sugar Value (mg/dL) <span class="text-danger">*</span></label>
                            <input type="number" step="0.1" min="20" max="1000" class="form-control"
                                   id="value" name="value" required
                                   value="<c:out value='${valueVal}' />"
                                   placeholder="e.g., 118.5">
                            <div class="form-text">Valid range: 20 to 1000 mg/dL.</div>
                        </div>

                        <div class="col-md-6">
                            <label for="readingType" class="form-label">Reading Type <span class="text-danger">*</span></label>
                            <select class="form-select" id="readingType" name="readingType" required>
                                <option value="">Select type...</option>
                                <option value="Fasting" ${readingTypeVal == 'Fasting' ? 'selected' : ''}>Fasting</option>
                                <option value="After meal" ${readingTypeVal == 'After meal' ? 'selected' : ''}>After meal</option>
                                <option value="Random" ${readingTypeVal == 'Random' ? 'selected' : ''}>Random</option>
                            </select>
                        </div>
                    </div>

                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label for="dateTime" class="form-label">Date &amp; Time <span class="text-danger">*</span></label>
                            <input type="datetime-local" class="form-control" id="dateTime" name="dateTime" required
                                   value="<c:out value='${dateTimeVal}' />">
                        </div>

                        <div class="col-md-6">
                            <label for="hba1c" class="form-label">HbA1c (%) <span class="text-muted">(optional)</span></label>
                            <input type="number" step="0.1" min="3" max="20" class="form-control"
                                   id="hba1c" name="hba1c"
                                   value="<c:out value='${hba1cVal}' />"
                                   placeholder="e.g., 6.8">
                            <div class="form-text">Optional lab value (3.0% to 20.0%).</div>
                        </div>
                    </div>

                    <div class="alert alert-light border small mb-4">
                        <strong>Abnormal Thresholds:</strong> Fasting &gt; 126 mg/dL or any reading &lt; 70 mg/dL will be flagged in red automatically.
                    </div>

                    <div class="d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary">Cancel</a>
                        <button type="submit" class="btn btn-success">Save Reading</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
