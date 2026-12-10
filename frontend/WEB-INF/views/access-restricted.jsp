<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Restricted" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="row justify-content-center py-5">
    <div class="col-md-7 col-lg-6">
        <div class="card card-clinic border-danger">
            <div class="card-header bg-danger text-white fw-semibold">
                HTTP 403 &mdash; Access Restricted
            </div>
            <div class="card-body p-4 text-center">
                <h3 class="h4 text-danger mb-3">Access Restricted</h3>
                <p class="mb-3">
                    Your current role
                    (<span class="badge bg-secondary"><c:out value="${sessionScope.role}" /></span>)
                    does not have permission to perform this action or view this page.
                </p>
                <p class="text-muted small mb-4">
                    Only a Doctor can add or edit patients, manage medicines and allergies, archive records, or view the audit log.
                </p>
                <a href="${pageContext.request.contextPath}/patients" class="btn btn-navy">
                    Return to Patient Directory
                </a>
            </div>
        </div>
    </div>
</div>

<%@ include file="fragments/footer.jsp" %>
