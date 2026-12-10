<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Blood Sugar Trend Graph" scope="request" />
<c:set var="activeNav" value="patients" scope="request" />
<%@ include file="fragments/header.jsp" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-2 mb-3">
    <div>
        <a href="${pageContext.request.contextPath}/patients/view?id=${patient.id}" class="text-decoration-none small">
            &larr; Back to <c:out value="${patient.name}" /> (#<c:out value="${patient.id}" />)
        </a>
        <h2 class="h4 mt-1 mb-0">
            Blood Sugar Trend &mdash; <c:out value="${patient.name}" />
        </h2>
    </div>
    <c:if test="${not patient.archived}">
        <a href="${pageContext.request.contextPath}/readings/add?patientId=${patient.id}" class="btn btn-success btn-sm">
            + Add Reading
        </a>
    </c:if>
</div>

<div class="card card-clinic mb-4">
    <div class="card-header card-header-navy d-flex justify-content-between align-items-center">
        <span>Blood Sugar Readings Over Time (mg/dL)</span>
        <span class="badge bg-light text-dark"><c:out value="${readings.size()}" /> total readings</span>
    </div>
    <div class="card-body">
        <!-- Legend explaining colours and reference thresholds -->
        <div class="d-flex flex-wrap gap-4 small mb-3 p-2 bg-light rounded border">
            <span>
                <span class="legend-dot" style="background-color: #0d6efd;"></span>
                <strong>Normal Reading</strong>
            </span>
            <span>
                <span class="legend-dot legend-dot-lg" style="background-color: #dc3545;"></span>
                <strong>Abnormal Reading</strong> (Fasting &gt; 126 mg/dL or Any &lt; 70 mg/dL)
            </span>
            <span>
                <span class="legend-line-dashed" style="border-color: #dc3545;"></span>
                Fasting Upper Limit (126 mg/dL)
            </span>
            <span>
                <span class="legend-line-dashed" style="border-color: #fd7e14;"></span>
                Low Sugar Limit (70 mg/dL)
            </span>
        </div>

        <c:choose>
            <c:when test="${empty readings}">
                <div class="text-center text-muted py-5">
                    No blood sugar readings available to plot for this patient.
                </div>
            </c:when>
            <c:otherwise>
                <div style="position: relative; height: 360px;">
                    <canvas id="sugarTrendChart"></canvas>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="card card-clinic">
    <div class="card-header card-header-navy">Complete Readings History (Chronological)</div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th>Date &amp; Time</th>
                    <th>Reading Type</th>
                    <th>Value (mg/dL)</th>
                    <th>HbA1c (%)</th>
                    <th>Status</th>
                    <th>Added By</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty readings}">
                        <tr>
                            <td colspan="6" class="text-center text-muted py-4">No readings recorded.</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="r" items="${readings}">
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

<c:if test="${not empty readings}">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
    <script>
        (function () {
            const labels = [
                <c:forEach var="r" items="${readings}" varStatus="st">
                "<c:out value='${r.chartLabel}' />"<c:if test="${!st.last}">,</c:if>
                </c:forEach>
            ];
            const values = [
                <c:forEach var="r" items="${readings}" varStatus="st">
                ${r.value}<c:if test="${!st.last}">,</c:if>
                </c:forEach>
            ];
            const readingTypes = [
                <c:forEach var="r" items="${readings}" varStatus="st">
                "<c:out value='${r.readingType}' />"<c:if test="${!st.last}">,</c:if>
                </c:forEach>
            ];
            const abnormalFlags = [
                <c:forEach var="r" items="${readings}" varStatus="st">
                ${r.abnormal}<c:if test="${!st.last}">,</c:if>
                </c:forEach>
            ];

            const pointColors = abnormalFlags.map(isAbn => isAbn ? '#dc3545' : '#0d6efd');
            const pointRadii = abnormalFlags.map(isAbn => isAbn ? 8 : 5);
            const pointHoverRadii = abnormalFlags.map(isAbn => isAbn ? 10 : 7);

            // Inline Chart.js plugin to draw horizontal dashed reference lines at 126 and 70 mg/dL
            const referenceLinesPlugin = {
                id: 'referenceLinesPlugin',
                afterDatasetsDraw(chart) {
                    const { ctx, chartArea: { left, right }, scales: { y } } = chart;
                    const drawLimitLine = (val, color, labelText) => {
                        const yPos = y.getPixelForValue(val);
                        if (yPos < chart.chartArea.top || yPos > chart.chartArea.bottom) {
                            return;
                        }
                        ctx.save();
                        ctx.beginPath();
                        ctx.setLineDash([6, 6]);
                        ctx.lineWidth = 2;
                        ctx.strokeStyle = color;
                        ctx.moveTo(left, yPos);
                        ctx.lineTo(right, yPos);
                        ctx.stroke();

                        ctx.fillStyle = color;
                        ctx.font = '600 11px sans-serif';
                        ctx.textAlign = 'right';
                        ctx.fillText(labelText, right - 6, yPos - 6);
                        ctx.restore();
                    };

                    drawLimitLine(126, '#dc3545', 'Fasting Limit (126)');
                    drawLimitLine(70, '#fd7e14', 'Low Limit (70)');
                }
            };

            const ctx = document.getElementById('sugarTrendChart').getContext('2d');
            new Chart(ctx, {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Blood Sugar (mg/dL)',
                        data: values,
                        borderColor: '#152c4e',
                        backgroundColor: 'rgba(21, 44, 78, 0.08)',
                        borderWidth: 2,
                        tension: 0.2,
                        fill: true,
                        pointBackgroundColor: pointColors,
                        pointBorderColor: pointColors,
                        pointRadius: pointRadii,
                        pointHoverRadius: pointHoverRadii
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            display: false
                        },
                        tooltip: {
                            callbacks: {
                                label: function (context) {
                                    const idx = context.dataIndex;
                                    const status = abnormalFlags[idx] ? 'ABNORMAL' : 'Normal';
                                    return readingTypes[idx] + ': ' + context.parsed.y + ' mg/dL (' + status + ')';
                                }
                            }
                        }
                    },
                    scales: {
                        x: {
                            title: {
                                display: true,
                                text: 'Date & Time'
                            }
                        },
                        y: {
                            title: {
                                display: true,
                                text: 'Blood Sugar (mg/dL)'
                            },
                            suggestedMin: 40,
                            suggestedMax: 220
                        }
                    }
                },
                plugins: [referenceLinesPlugin]
            });
        })();
    </script>
</c:if>

<%@ include file="fragments/footer.jsp" %>
