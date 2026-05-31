<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jspf/layout/page-context.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/head.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/header.jspf" %>
<%@ include file="/WEB-INF/jspf/components/alert.jspf" %>

<div class="layout">
    <%@ include file="/WEB-INF/jspf/layout/sidebar.jspf" %>

    <main style="display:grid;gap:18px;">
        <section class="panel">
            <h2><%= html(currentStep.getLabel()) %></h2>
            <p class="muted"><%= html(currentStep.getDescription()) %></p>

            <% if (currentStep == GlobeWorkflowStep.WELCOME) { %>
                <%@ include file="/WEB-INF/jspf/sections/welcome.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC) { %>
                <%@ include file="/WEB-INF/jspf/sections/message-spec.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.FILING_INFO) { %>
                <%@ include file="/WEB-INF/jspf/sections/filing-info.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.GENERAL_SECTION) { %>
                <%@ include file="/WEB-INF/jspf/sections/general-section.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.SUMMARY) { %>
                <%@ include file="/WEB-INF/jspf/sections/summary.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.JURISDICTION_SECTION) { %>
                <%@ include file="/WEB-INF/jspf/sections/jurisdiction-section.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.UTPR_ATTRIBUTION) { %>
                <%@ include file="/WEB-INF/jspf/sections/utpr-attribution.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.REVIEW) { %>
                <%@ include file="/WEB-INF/jspf/sections/review.jspf" %>
            <% } else if (currentStep == GlobeWorkflowStep.EXPORT) { %>
                <%@ include file="/WEB-INF/jspf/sections/export.jspf" %>
            <% } %>

            <%@ include file="/WEB-INF/jspf/layout/step-actions.jspf" %>
        </section>

        <%@ include file="/WEB-INF/jspf/layout/validation-messages.jspf" %>
    </main>
<%@ include file="/WEB-INF/jspf/layout/footer.jspf" %>
<%@ include file="/WEB-INF/jspf/layout/scripts.jspf" %>
