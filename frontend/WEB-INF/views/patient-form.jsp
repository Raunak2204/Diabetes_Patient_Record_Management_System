<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="isEdit" value="${mode == 'edit'}" />
<c:set var="pageTitle" value="${isEdit ? 'Edit Patient' : 'Add Patient'}" scope="request" />
<c:set var="activeNav" value="${isEdit ? 'patients' : 'addPatient'}" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2 class="h4 mb-0">
                <c:choose>
                    <c:when test="${isEdit}">Edit Patient #<c:out value="${patient.id}" /></c:when>
                    <c:otherwise>Register New Patient</c:otherwise>
                </c:choose>
            </h2>
            <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary btn-sm">
                &larr; Back to Patients
            </a>
        </div>

        <div class="card card-clinic">
            <div class="card-header card-header-navy">
                Patient Demographics &amp; Diagnosis
            </div>
            <div class="card-body p-4">
                <c:if test="${not empty error}">
                    <div class="alert alert-danger" role="alert">
                        <c:out value="${error}" />
                    </div>
                </c:if>

                <form method="post"
                      action="${pageContext.request.contextPath}${isEdit ? '/patients/edit' : '/patients/add'}">
                    <c:if test="${isEdit}">
                        <input type="hidden" name="id" value="<c:out value='${patient.id}' />">
                    </c:if>

                    <div class="mb-3">
                        <label for="name" class="form-label">Full Name <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="name" name="name" maxlength="100" required
                               value="<c:out value='${patient.name}' />" placeholder="Enter patient full name">
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label for="age" class="form-label">Age (years) <span class="text-danger">*</span></label>
                            <input type="number" class="form-control" id="age" name="age" min="1" max="120" required
                                   value="<c:out value='${patient.age > 0 ? patient.age : ""}' />"
                                   placeholder="e.g., 45">
                        </div>
                        <div class="col-md-4">
                            <label for="gender" class="form-label">Gender <span class="text-danger">*</span></label>
                            <select class="form-select" id="gender" name="gender" required>
                                <option value="">Select gender...</option>
                                <option value="Male" ${patient.gender == 'Male' ? 'selected' : ''}>Male</option>
                                <option value="Female" ${patient.gender == 'Female' ? 'selected' : ''}>Female</option>
                                <option value="Other" ${patient.gender == 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label for="phone" class="form-label">Phone <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="phone" name="phone" maxlength="20" required
                                   value="<c:out value='${patient.phone}' />" placeholder="e.g., 9876543210">
                        </div>
                    </div>

                    <div class="mb-4">
                        <label for="diabetesType" class="form-label">Diabetes Type <span class="text-danger">*</span></label>
                        <select class="form-select" id="diabetesType" name="diabetesType" required>
                            <option value="">Select diabetes type...</option>
                            <option value="Type 1" ${patient.diabetesType == 'Type 1' ? 'selected' : ''}>Type 1</option>
                            <option value="Type 2" ${patient.diabetesType == 'Type 2' ? 'selected' : ''}>Type 2</option>
                            <option value="Gestational" ${patient.diabetesType == 'Gestational' ? 'selected' : ''}>Gestational</option>
                            <option value="Prediabetes" ${patient.diabetesType == 'Prediabetes' ? 'selected' : ''}>Prediabetes</option>
                        </select>
                    </div>

                    <c:if test="${not isEdit}">
                        <p class="text-muted small mb-4">
                            New patients are created with status <strong>ACTIVE</strong>. Allergies, medicines, and clinical notes can be added from the patient profile.
                        </p>
                    </c:if>

                    <div class="d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/patients" class="btn btn-outline-secondary">Cancel</a>
                        <button type="submit" class="btn btn-success">
                            <c:choose>
                                <c:when test="${isEdit}">Save Changes</c:when>
                                <c:otherwise>Save Patient</c:otherwise>
                            </c:choose>
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
