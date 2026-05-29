<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.openglobexml.model.AccountingInfo" %>
<%@ page import="fr.openglobexml.model.DocSpec" %>
<%@ page import="fr.openglobexml.model.FilingEntity" %>
<%@ page import="fr.openglobexml.model.FilingInfo" %>
<%@ page import="fr.openglobexml.model.GeneralSection" %>
<%@ page import="fr.openglobexml.model.GlobeReturn" %>
<%@ page import="fr.openglobexml.model.MessageSpec" %>
<%@ page import="fr.openglobexml.model.ReportingPeriod" %>
<%@ page import="fr.openglobexml.service.reference.ReferenceOption" %>
<%@ page import="fr.openglobexml.service.validation.ValidationMessage" %>
<%@ page import="fr.openglobexml.service.validation.ValidationResult" %>
<%@ page import="fr.openglobexml.service.validation.ValidationSeverity" %>
<%@ page import="fr.openglobexml.service.workflow.GlobeWorkflowStep" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.time.LocalDateTime" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%!
    private static final DateTimeFormatter DATE_TIME_LOCAL_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private String value(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String html(Object value) {
        if (value == null) {
            return "";
        }
        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String dateValue(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private String dateTimeLocalValue(LocalDateTime value) {
        if (value == null) {
            return "";
        }
        return value.withSecond(0).withNano(0).format(DATE_TIME_LOCAL_FORMATTER);
    }

    private String periodDisplay(ReportingPeriod period) {
        if (period == null || (period.getStartDate() == null && period.getEndDate() == null)) {
            return "";
        }
        if (period.getStartDate() != null && period.getEndDate() != null) {
            return period.getStartDate() + " au " + period.getEndDate();
        }
        if (period.getStartDate() != null) {
            return "A partir du " + period.getStartDate();
        }
        return "Jusqu'au " + period.getEndDate();
    }

    private String commaSeparated(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String item : values) {
            if (item == null || item.isBlank()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(item.trim());
        }
        return builder.toString();
    }

    private String displayValue(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return "Non renseigne";
        }
        return String.valueOf(value);
    }

    private String selected(String currentValue, String optionValue) {
        if (currentValue == null || optionValue == null) {
            return "";
        }
        return currentValue.equals(optionValue) ? "selected" : "";
    }

    private String helpText(Map<String, String> help, String key) {
        if (help == null || key == null) {
            return "";
        }
        String text = help.get(key);
        return text == null ? "" : text;
    }

    private boolean containsOption(List<ReferenceOption> options, String value) {
        if (options == null || value == null) {
            return false;
        }
        for (ReferenceOption option : options) {
            if (option != null && value.equals(option.getCode())) {
                return true;
            }
        }
        return false;
    }

    private String validationClass(ValidationSeverity severity) {
        if (severity == ValidationSeverity.BLOCKING) {
            return "blocking";
        }
        if (severity == ValidationSeverity.ERROR) {
            return "error";
        }
        if (severity == ValidationSeverity.WARNING) {
            return "warning";
        }
        return "info";
    }
%>
<%
    GlobeReturn draft = (GlobeReturn) request.getAttribute("draft");
    List<GlobeWorkflowStep> workflowSteps = (List<GlobeWorkflowStep>) request.getAttribute("workflowSteps");
    if (workflowSteps == null) {
        workflowSteps = Collections.emptyList();
    }

    GlobeWorkflowStep currentStep = (GlobeWorkflowStep) request.getAttribute("currentStep");
    if (currentStep == null) {
        currentStep = GlobeWorkflowStep.WELCOME;
    }

    Object completionObject = request.getAttribute("completionPercentage");
    int completionPercentage = completionObject instanceof Number ? ((Number) completionObject).intValue() : 0;

    ValidationResult validationResult = (ValidationResult) request.getAttribute("validationResult");
    Map<GlobeWorkflowStep, Boolean> accessibleSteps =
            (Map<GlobeWorkflowStep, Boolean>) request.getAttribute("accessibleSteps");
    if (accessibleSteps == null) {
        accessibleSteps = Collections.emptyMap();
    }

    boolean canGoPrevious = Boolean.TRUE.equals(request.getAttribute("canGoPrevious"));
    boolean canGoNext = Boolean.TRUE.equals(request.getAttribute("canGoNext"));
    String contextPath = request.getContextPath();
    String appAction = contextPath + "/app";
    Object flashMessageObject = request.getAttribute("flashMessage");
    String flashMessage = flashMessageObject instanceof String ? (String) flashMessageObject : null;

    MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
    List<ReferenceOption> messageTypeIndicOptions =
            (List<ReferenceOption>) request.getAttribute("messageTypeIndicOptions");
    if (messageTypeIndicOptions == null) {
        messageTypeIndicOptions = Collections.emptyList();
    }
    List<ReferenceOption> commonCountryCodes =
            (List<ReferenceOption>) request.getAttribute("commonCountryCodes");
    if (commonCountryCodes == null) {
        commonCountryCodes = Collections.emptyList();
    }
    List<ReferenceOption> commonCurrencyCodes =
            (List<ReferenceOption>) request.getAttribute("commonCurrencyCodes");
    if (commonCurrencyCodes == null) {
        commonCurrencyCodes = Collections.emptyList();
    }
    List<ReferenceOption> docTypeIndicOptions =
            (List<ReferenceOption>) request.getAttribute("docTypeIndicOptions");
    if (docTypeIndicOptions == null) {
        docTypeIndicOptions = Collections.emptyList();
    }
    List<ReferenceOption> filingEntityRoleOptions =
            (List<ReferenceOption>) request.getAttribute("filingEntityRoleOptions");
    if (filingEntityRoleOptions == null) {
        filingEntityRoleOptions = Collections.emptyList();
    }
    List<ReferenceOption> tinTypeOptions =
            (List<ReferenceOption>) request.getAttribute("tinTypeOptions");
    if (tinTypeOptions == null) {
        tinTypeOptions = Collections.emptyList();
    }
    List<ReferenceOption> cfsOfUpeOptions =
            (List<ReferenceOption>) request.getAttribute("cfsOfUpeOptions");
    if (cfsOfUpeOptions == null) {
        cfsOfUpeOptions = Collections.emptyList();
    }
    String suggestedMessageRefId = (String) request.getAttribute("suggestedMessageRefId");
    boolean canSuggestMessageRefId = Boolean.TRUE.equals(request.getAttribute("canSuggestMessageRefId"));
    String messageRefIdExplanation = (String) request.getAttribute("messageRefIdExplanation");
    String messageRefIdFormat = (String) request.getAttribute("messageRefIdFormat");
    String messageRefIdExample = (String) request.getAttribute("messageRefIdExample");
    boolean isFrenchFiling = Boolean.TRUE.equals(request.getAttribute("isFrenchFiling"));
    Map<String, String> messageSpecHelp = (Map<String, String>) request.getAttribute("messageSpecHelp");
    FilingInfo filingInfo = (FilingInfo) request.getAttribute("filingInfo");
    if (filingInfo == null && draft != null) {
        filingInfo = draft.getFilingInfo();
    }
    FilingEntity filingEntity = (FilingEntity) request.getAttribute("filingEntity");
    if (filingEntity == null && filingInfo != null) {
        filingEntity = filingInfo.getFilingEntity();
    }
    AccountingInfo accountingInfo = (AccountingInfo) request.getAttribute("accountingInfo");
    if (accountingInfo == null && filingInfo != null) {
        accountingInfo = filingInfo.getAccountingInfo();
    }
    ReportingPeriod filingPeriod = (ReportingPeriod) request.getAttribute("filingPeriod");
    if (filingPeriod == null && filingInfo != null) {
        filingPeriod = filingInfo.getPeriod();
    }
    DocSpec filingDocSpec = (DocSpec) request.getAttribute("filingDocSpec");
    if (filingDocSpec == null && filingInfo != null) {
        filingDocSpec = filingInfo.getDocSpec();
    }
    String suggestedFilingDocRefId = (String) request.getAttribute("suggestedFilingDocRefId");
    boolean canSuggestFilingDocRefId = Boolean.TRUE.equals(request.getAttribute("canSuggestFilingDocRefId"));
    String filingDocRefIdExplanation = (String) request.getAttribute("filingDocRefIdExplanation");
    Map<String, String> filingInfoHelp = (Map<String, String>) request.getAttribute("filingInfoHelp");
    GeneralSection generalSection = draft != null ? draft.getGeneralSection() : null;
    DocSpec generalDocSpec = generalSection != null ? generalSection.getDocSpec() : null;

    int summaryCount = draft != null && draft.getSummaries() != null ? draft.getSummaries().size() : 0;
    int jurisdictionCount = draft != null && draft.getJurisdictionSections() != null
            ? draft.getJurisdictionSections().size()
            : 0;
    int utprCount = draft != null && draft.getUtprAttributions() != null ? draft.getUtprAttributions().size() : 0;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Open GloBeXML - Application</title>
    <style>
        :root {
            --color-ink: #172033;
            --color-muted: #647084;
            --color-line: #d8dde8;
            --color-surface: #ffffff;
            --color-page: #f6f8fb;
            --color-primary: #2457c5;
            --color-primary-dark: #1d469f;
            --color-accent: #1f8a70;
            --color-danger: #b42318;
            --color-warning: #946200;
            --color-info: #2457c5;
            --shadow-soft: 0 14px 34px rgba(23, 32, 51, 0.07);
        }

        * {
            box-sizing: border-box;
        }

        body {
            min-height: 100vh;
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            color: var(--color-ink);
            background:
                linear-gradient(135deg, rgba(36, 87, 197, 0.08), transparent 36%),
                linear-gradient(315deg, rgba(31, 138, 112, 0.07), transparent 42%),
                var(--color-page);
        }

        button,
        input,
        select,
        textarea {
            font: inherit;
        }

        textarea {
            resize: vertical;
        }

        .page {
            width: min(1240px, calc(100% - 32px));
            margin: 0 auto;
            padding: 28px 0;
        }

        .topbar {
            display: flex;
            gap: 18px;
            align-items: flex-start;
            justify-content: space-between;
            margin-bottom: 22px;
        }

        .eyebrow {
            margin: 0 0 7px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 700;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        h1 {
            margin: 0;
            font-size: clamp(2rem, 4vw, 3.2rem);
            line-height: 1;
            letter-spacing: 0;
        }

        .subtitle {
            margin: 10px 0 0;
            color: var(--color-primary-dark);
            font-size: 1.15rem;
            font-weight: 700;
        }

        .top-actions,
        .step-actions,
        .inline-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
        }

        .flash-message {
            margin: 0 0 18px;
            padding: 13px 15px;
            border: 1px solid #cfe5dc;
            border-left: 4px solid var(--color-accent);
            border-radius: 8px;
            color: #17644f;
            background: #f2fbf7;
            font-weight: 700;
            line-height: 1.45;
        }

        .button {
            display: inline-flex;
            min-height: 42px;
            align-items: center;
            justify-content: center;
            padding: 0 15px;
            border: 1px solid transparent;
            border-radius: 6px;
            cursor: pointer;
            font-size: 0.94rem;
            font-weight: 700;
            line-height: 1.2;
            text-decoration: none;
            transition: background-color 160ms ease, border-color 160ms ease, color 160ms ease;
        }

        .button:disabled {
            cursor: not-allowed;
            opacity: 0.45;
        }

        .button-primary {
            color: #ffffff;
            background: var(--color-primary);
            border-color: var(--color-primary);
        }

        .button-primary:hover,
        .button-primary:focus {
            background: var(--color-primary-dark);
            border-color: var(--color-primary-dark);
        }

        .button-secondary {
            color: var(--color-primary-dark);
            background: #ffffff;
            border-color: var(--color-line);
        }

        .button-secondary:hover,
        .button-secondary:focus {
            border-color: var(--color-primary);
        }

        .button-danger {
            color: var(--color-danger);
            background: #ffffff;
            border-color: #f1b8b3;
        }

        .layout {
            display: grid;
            grid-template-columns: 310px minmax(0, 1fr);
            gap: 22px;
            align-items: start;
        }

        .sidebar,
        .main-panel,
        .messages-panel {
            border: 1px solid rgba(216, 221, 232, 0.9);
            border-radius: 8px;
            background: rgba(255, 255, 255, 0.93);
            box-shadow: var(--shadow-soft);
        }

        .sidebar {
            padding: 18px;
            position: sticky;
            top: 20px;
        }

        .progress-header {
            display: flex;
            align-items: baseline;
            justify-content: space-between;
            gap: 14px;
            margin-bottom: 10px;
        }

        .progress-header h2,
        .main-panel h2,
        .messages-panel h2 {
            margin: 0;
            font-size: 1.02rem;
        }

        .progress-value {
            color: var(--color-primary-dark);
            font-size: 1.35rem;
            font-weight: 800;
        }

        .progress-track {
            width: 100%;
            height: 10px;
            overflow: hidden;
            border-radius: 999px;
            background: #e7ebf3;
        }

        .progress-fill {
            height: 100%;
            border-radius: inherit;
            background: var(--color-accent);
        }

        .workflow {
            display: grid;
            gap: 8px;
            margin-top: 18px;
        }

        .workflow form {
            margin: 0;
        }

        .workflow-step {
            display: grid;
            width: 100%;
            grid-template-columns: 34px minmax(0, 1fr);
            gap: 10px;
            align-items: start;
            padding: 10px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            color: var(--color-ink);
            background: #ffffff;
            cursor: pointer;
            text-align: left;
        }

        .workflow-step[disabled] {
            cursor: not-allowed;
            opacity: 0.55;
        }

        .workflow-step.current {
            border-color: var(--color-primary);
            background: #f3f7ff;
            box-shadow: inset 4px 0 0 var(--color-primary);
        }

        .step-number {
            display: inline-flex;
            width: 28px;
            height: 28px;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            color: #ffffff;
            background: var(--color-primary);
            font-size: 0.78rem;
            font-weight: 800;
        }

        .step-label {
            display: block;
            font-weight: 800;
        }

        .step-description {
            display: block;
            margin-top: 4px;
            color: var(--color-muted);
            font-size: 0.82rem;
            line-height: 1.35;
        }

        .content-stack {
            display: grid;
            gap: 18px;
        }

        .main-panel,
        .messages-panel {
            padding: 24px;
        }

        .current-step-label {
            margin: 0 0 7px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 800;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        .step-summary {
            margin: 0;
            color: var(--color-muted);
            line-height: 1.65;
        }

        .field-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 12px;
            margin: 20px 0 0;
        }

        .field-item {
            min-height: 74px;
            padding: 14px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .field-item strong {
            display: block;
            margin-bottom: 6px;
        }

        .field-item span {
            color: var(--color-muted);
            font-size: 0.92rem;
            line-height: 1.45;
        }

        .block-form {
            margin-top: 22px;
            padding-top: 20px;
            border-top: 1px solid var(--color-line);
        }

        .block-form h3 {
            margin: 0 0 14px;
            font-size: 1rem;
        }

        .form-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 14px;
        }

        .form-field {
            display: grid;
            gap: 6px;
        }

        .form-field-full {
            grid-column: 1 / -1;
        }

        .form-field label {
            color: var(--color-ink);
            font-size: 0.9rem;
            font-weight: 800;
        }

        .form-field input,
        .form-field select,
        .form-field textarea {
            width: 100%;
            min-height: 42px;
            padding: 9px 11px;
            border: 1px solid var(--color-line);
            border-radius: 6px;
            color: var(--color-ink);
            background: #ffffff;
        }

        .form-field textarea {
            min-height: 86px;
        }

        .form-field input[readonly] {
            color: var(--color-primary-dark);
            background: #f3f7ff;
            font-weight: 800;
        }

        .required-marker {
            color: var(--color-danger);
        }

        .field-help,
        .suggestion-text {
            color: var(--color-muted);
            font-size: 0.82rem;
            line-height: 1.4;
        }

        .form-section-title {
            grid-column: 1 / -1;
            margin-top: 6px;
            padding-top: 12px;
            border-top: 1px solid var(--color-line);
            color: var(--color-primary-dark);
            font-size: 0.9rem;
            font-weight: 800;
        }

        .form-section-title:first-child {
            margin-top: 0;
            padding-top: 0;
            border-top: 0;
        }

        .message-ref-guidance,
        .suggestion-box,
        .diagnostic-panel {
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .message-ref-guidance {
            display: grid;
            gap: 7px;
            padding: 12px;
        }

        .message-ref-guidance p {
            margin: 0;
            color: var(--color-muted);
            line-height: 1.45;
        }

        .message-ref-guidance strong {
            color: var(--color-ink);
        }

        .suggestion-box {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            align-items: center;
            justify-content: space-between;
            padding: 11px 12px;
        }

        .suggestion-value {
            display: block;
            margin-top: 4px;
            color: var(--color-primary-dark);
            font-weight: 800;
            overflow-wrap: anywhere;
        }

        .diagnostic-panel {
            margin-top: 18px;
            padding: 15px;
        }

        .diagnostic-panel h3 {
            margin: 0 0 12px;
        }

        .diagnostic-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 10px;
        }

        .diagnostic-item {
            display: grid;
            gap: 4px;
            min-width: 0;
        }

        .diagnostic-label {
            color: var(--color-muted);
            font-size: 0.78rem;
            font-weight: 800;
            text-transform: uppercase;
        }

        .diagnostic-value {
            overflow-wrap: anywhere;
            font-weight: 700;
        }

        .form-actions {
            margin-top: 16px;
        }

        .draft-stats {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 12px;
            margin-top: 20px;
        }

        .stat {
            padding: 14px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .stat-value {
            display: block;
            color: var(--color-primary-dark);
            font-size: 1.6rem;
            font-weight: 800;
        }

        .stat-label {
            color: var(--color-muted);
            font-size: 0.88rem;
        }

        .messages-list {
            display: grid;
            gap: 10px;
            margin: 16px 0 0;
            padding: 0;
            list-style: none;
        }

        .validation-message {
            padding: 12px 14px;
            border: 1px solid var(--color-line);
            border-left-width: 4px;
            border-radius: 8px;
            background: #ffffff;
        }

        .validation-message.info {
            border-left-color: var(--color-info);
        }

        .validation-message.warning {
            border-left-color: var(--color-warning);
        }

        .validation-message.error,
        .validation-message.blocking {
            border-left-color: var(--color-danger);
        }

        .message-severity {
            display: inline-block;
            margin-bottom: 4px;
            color: var(--color-muted);
            font-size: 0.76rem;
            font-weight: 800;
            letter-spacing: 0.06em;
            text-transform: uppercase;
        }

        .message-text {
            margin: 0;
            line-height: 1.5;
        }

        .message-path {
            margin-top: 4px;
            color: var(--color-muted);
            font-size: 0.84rem;
        }

        .empty-state {
            margin: 16px 0 0;
            padding: 14px;
            border: 1px solid #cfe5dc;
            border-radius: 8px;
            color: #17644f;
            background: #f2fbf7;
        }

        .step-actions {
            margin-top: 22px;
            padding-top: 18px;
            border-top: 1px solid var(--color-line);
        }

        .step-actions form,
        .top-actions form,
        .inline-actions form {
            margin: 0;
        }

        @media (max-width: 920px) {
            .topbar {
                flex-direction: column;
            }

            .layout {
                grid-template-columns: 1fr;
            }

            .sidebar {
                position: static;
            }
        }

        @media (max-width: 620px) {
            .page {
                width: min(100% - 24px, 1240px);
                padding-top: 18px;
            }

            .top-actions,
            .step-actions,
            .top-actions form,
            .step-actions form,
            .button {
                width: 100%;
            }

            .field-grid,
            .form-grid,
            .diagnostic-grid,
            .draft-stats {
                grid-template-columns: 1fr;
            }

            .form-field-full {
                grid-column: auto;
            }
        }
    </style>
</head>
<body>
<div class="page">
    <header class="topbar">
        <div>
            <p class="eyebrow">Pilier 2 / GIR XML</p>
            <h1>Open GloBeXML</h1>
            <p class="subtitle">Espace de pr&eacute;paration de la d&eacute;claration</p>
        </div>

        <div class="top-actions" aria-label="Actions du brouillon">
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="new-draft">
                <button class="button button-primary" type="submit">Nouveau brouillon</button>
            </form>
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="reset-draft">
                <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                <button class="button button-danger" type="submit">R&eacute;initialiser</button>
            </form>
            <a class="button button-secondary" href="<%= html(contextPath) %>/">Retour accueil</a>
        </div>
    </header>

    <% if (flashMessage != null && !flashMessage.isBlank()) { %>
        <div class="flash-message"><%= html(flashMessage) %></div>
    <% } %>

    <div class="layout">
        <aside class="sidebar" aria-label="Workflow">
            <div class="progress-header">
                <h2>Avancement</h2>
                <span class="progress-value"><%= completionPercentage %>%</span>
            </div>
            <div class="progress-track" aria-label="Pourcentage d'avancement">
                <div class="progress-fill" style="width: <%= completionPercentage %>%"></div>
            </div>

            <nav class="workflow" aria-label="Etapes du workflow">
                <% for (GlobeWorkflowStep step : workflowSteps) {
                    boolean accessible = Boolean.TRUE.equals(accessibleSteps.get(step));
                    boolean current = step == currentStep;
                    String buttonClass = "workflow-step" + (current ? " current" : "");
                %>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="go-step">
                        <input type="hidden" name="step" value="<%= html(step.getCode()) %>">
                        <button class="<%= buttonClass %>" type="submit" <%= accessible ? "" : "disabled" %>>
                            <span class="step-number"><%= step.ordinal() + 1 %></span>
                            <span>
                                <span class="step-label"><%= html(step.getLabel()) %></span>
                                <span class="step-description"><%= html(step.getDescription()) %></span>
                            </span>
                        </button>
                    </form>
                <% } %>
            </nav>
        </aside>

        <main class="content-stack">
            <section class="main-panel" aria-labelledby="current-step-title">
                <p class="current-step-label">Etape courante</p>
                <h2 id="current-step-title"><%= html(currentStep.getLabel()) %></h2>
                <p class="step-summary"><%= html(currentStep.getDescription()) %></p>

                <% if (currentStep == GlobeWorkflowStep.WELCOME) { %>
                    <div class="field-grid">
                        <div class="field-item">
                            <strong>Demarrage du parcours</strong>
                            <span>Le brouillon courant est cree automatiquement et conserve dans la session HTTP.</span>
                        </div>
                        <div class="field-item">
                            <strong>Preparation progressive</strong>
                            <span>Chaque bloc sera transforme en formulaire dedie au fil des prochaines etapes.</span>
                        </div>
                    </div>
                    <div class="inline-actions" style="margin-top: 20px;">
                        <form action="<%= html(appAction) %>" method="post">
                            <input type="hidden" name="action" value="go-step">
                            <input type="hidden" name="step" value="message-spec">
                            <button class="button button-primary" type="submit">Commencer</button>
                        </form>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC) { %>
                    <%
                        String transmittingCountry = messageSpec != null ? messageSpec.getTransmittingCountry() : null;
                        String receivingCountry = messageSpec != null ? messageSpec.getReceivingCountry() : null;
                        String messageType = messageSpec != null ? messageSpec.getMessageType() : null;
                        String messageTypeIndic = messageSpec != null ? messageSpec.getMessageTypeIndic() : null;
                    %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Parametres France</strong><span>Pays emetteur, pays destinataire et type GIR attendus pour le depot.</span></div>
                        <div class="field-item"><strong>Identification</strong><span>Reference unique du message et indicateur de creation, correction ou absence de donnees.</span></div>
                        <div class="field-item"><strong>Periode et horodatage</strong><span>Dernier jour de l'exercice declare et date de constitution du message.</span></div>
                        <div class="field-item"><strong>Aide a la saisie</strong><span>Les valeurs par defaut sont proposees sans ecraser les champs deja renseignes.</span></div>
                    </div>
                    <form id="message-ref-suggestion-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="apply-message-ref-suggestion">
                        <input type="hidden" name="step" value="message-spec">
                    </form>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="save-step">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <h3>Saisie du bloc MessageSpec</h3>
                        <div class="form-grid">
                            <div class="form-section-title">Parametres France / technique</div>
                            <div class="form-field">
                                <label for="message-transmitting-country">TransmittingCountry <span class="required-marker">*</span></label>
                                <select id="message-transmitting-country" name="messageSpec.transmittingCountry" required>
                                    <option value="" <%= transmittingCountry == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (transmittingCountry != null && !containsOption(commonCountryCodes, transmittingCountry)) { %>
                                        <option value="<%= html(transmittingCountry) %>" selected><%= html(transmittingCountry) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : commonCountryCodes) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(transmittingCountry, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "TransmittingCountry")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="message-receiving-country">ReceivingCountry <span class="required-marker">*</span></label>
                                <select id="message-receiving-country" name="messageSpec.receivingCountry" required>
                                    <option value="" <%= receivingCountry == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (receivingCountry != null && !containsOption(commonCountryCodes, receivingCountry)) { %>
                                        <option value="<%= html(receivingCountry) %>" selected><%= html(receivingCountry) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : commonCountryCodes) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(receivingCountry, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "ReceivingCountry")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="message-type">MessageType <span class="required-marker">*</span></label>
                                <input id="message-type" name="messageSpec.messageType" type="text" value="<%= html(messageType) %>" readonly required>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "MessageType")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="message-type-indic">MessageTypeIndic <span class="required-marker">*</span></label>
                                <select id="message-type-indic" name="messageSpec.messageTypeIndic" required>
                                    <option value="" <%= messageTypeIndic == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (messageTypeIndic != null && !containsOption(messageTypeIndicOptions, messageTypeIndic)) { %>
                                        <option value="<%= html(messageTypeIndic) %>" selected><%= html(messageTypeIndic) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : messageTypeIndicOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(messageTypeIndic, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "MessageTypeIndic")) %></span>
                            </div>
                            <div class="form-section-title">Identification du message</div>
                            <div class="form-field form-field-full">
                                <label for="message-ref-id">MessageRefId <span class="required-marker">*</span></label>
                                <input id="message-ref-id" name="messageSpec.messageRefId" type="text" maxlength="200" value="<%= html(messageSpec != null ? messageSpec.getMessageRefId() : null) %>" required>
                                <div class="message-ref-guidance">
                                    <p><strong>Format attendu pour un d&eacute;p&ocirc;t France :</strong> <%= html(messageRefIdFormat) %>.</p>
                                    <p><%= html(messageRefIdExplanation) %></p>
                                    <% if (suggestedMessageRefId != null && !suggestedMessageRefId.isBlank()) { %>
                                        <p><strong>Suggestion :</strong> <span class="suggestion-value"><%= html(suggestedMessageRefId) %></span></p>
                                    <% } else { %>
                                        <p><strong>Exemple :</strong> <%= html(messageRefIdExample) %></p>
                                    <% } %>
                                    <p>Pour un d&eacute;p&ocirc;t en France, le MessageRefId doit &ecirc;tre concat&eacute;n&eacute; sans espace, sans tiret et sans underscore. Il doit rester unique dans le temps.</p>
                                </div>
                                <div class="suggestion-box">
                                    <span class="suggestion-text">
                                        <%= canSuggestMessageRefId ? "La reference suggeree peut etre appliquee ou modifiee manuellement." : html(messageRefIdExplanation) %>
                                    </span>
                                    <button class="button button-secondary" type="submit" form="message-ref-suggestion-form" <%= canSuggestMessageRefId ? "" : "disabled" %>>Utiliser la r&eacute;f&eacute;rence sugg&eacute;r&eacute;e</button>
                                </div>
                            </div>
                            <div class="form-section-title">Periode et horodatage</div>
                            <div class="form-field">
                                <label for="message-reporting-period">ReportingPeriod <span class="required-marker">*</span></label>
                                <input id="message-reporting-period" name="messageSpec.reportingPeriod" type="date" value="<%= html(dateValue(messageSpec != null ? messageSpec.getReportingPeriod() : null)) %>" required>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "ReportingPeriod")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="message-timestamp">Timestamp <span class="required-marker">*</span></label>
                                <input id="message-timestamp" name="messageSpec.timestamp" type="datetime-local" value="<%= html(dateTimeLocalValue(messageSpec != null ? messageSpec.getTimestamp() : null)) %>" required>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "Timestamp")) %></span>
                            </div>
                            <div class="form-section-title">Informations optionnelles</div>
                            <div class="form-field">
                                <label for="message-sending-entity-in">SendingEntityIN</label>
                                <input id="message-sending-entity-in" name="messageSpec.sendingEntityIn" type="text" value="<%= html(messageSpec != null ? messageSpec.getSendingEntityIn() : null) %>">
                                <span class="field-help">Identifiant technique de l'entite emettrice lorsque disponible.</span>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="message-contact">Contact</label>
                                <input id="message-contact" name="messageSpec.contact" type="text" value="<%= html(messageSpec != null ? messageSpec.getContact() : null) %>">
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "Contact")) %></span>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="message-warning">Warning</label>
                                <textarea id="message-warning" name="messageSpec.warning"><%= html(messageSpec != null ? messageSpec.getWarning() : null) %></textarea>
                                <span class="field-help"><%= html(helpText(messageSpecHelp, "Warning")) %></span>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="button button-primary" type="submit">Enregistrer ce bloc</button>
                        </div>
                    </form>
                    <aside class="diagnostic-panel" aria-labelledby="message-spec-diagnostic-title">
                        <h3 id="message-spec-diagnostic-title">&Eacute;tat du bloc</h3>
                        <div class="diagnostic-grid">
                            <div class="diagnostic-item"><span class="diagnostic-label">Complet</span><span class="diagnostic-value"><%= messageSpec != null && messageSpec.isComplete() ? "oui" : "non" %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Type de message</span><span class="diagnostic-value"><%= html(displayValue(messageType)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Pays emetteur</span><span class="diagnostic-value"><%= html(displayValue(transmittingCountry)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Pays destinataire</span><span class="diagnostic-value"><%= html(displayValue(receivingCountry)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Reporting period</span><span class="diagnostic-value"><%= html(displayValue(dateValue(messageSpec != null ? messageSpec.getReportingPeriod() : null))) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Timestamp</span><span class="diagnostic-value"><%= html(displayValue(dateTimeLocalValue(messageSpec != null ? messageSpec.getTimestamp() : null))) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Reference message</span><span class="diagnostic-value"><%= html(displayValue(messageSpec != null ? messageSpec.getMessageRefId() : null)) %></span></div>
                        </div>
                    </aside>
                <% } else if (currentStep == GlobeWorkflowStep.FILING_INFO) { %>
                    <%
                        String filingEntityName = filingEntity != null ? filingEntity.getName() : null;
                        String filingEntityTin = filingEntity != null ? filingEntity.getTin() : null;
                        String filingTinIssuedBy = filingEntity != null ? filingEntity.getTinIssuedBy() : null;
                        String filingTinType = filingEntity != null ? filingEntity.getTinType() : null;
                        String filingResidenceCountry = filingEntity != null ? filingEntity.getResidenceCountryCode() : null;
                        String filingRole = filingEntity != null ? filingEntity.getRole() : null;
                        String filingCfsType = accountingInfo != null ? accountingInfo.getConsolidatedFinancialStatementType() : null;
                        String filingCurrency = accountingInfo != null ? accountingInfo.getCurrencyCode() : null;
                        String filingDocTypeIndic = filingDocSpec != null ? filingDocSpec.getDocTypeIndic() : null;
                    %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite declarante</strong><span>Nom, TIN, pays de residence et references documentaires.</span></div>
                        <div class="field-item"><strong>Role</strong><span>Statut de l'entite dans le depot de la declaration.</span></div>
                        <div class="field-item"><strong>Groupe</strong><span>Nom du groupe MNE et informations complementaires.</span></div>
                        <div class="field-item"><strong>Periode</strong><span>Date de debut et date de fin de la periode fiscale.</span></div>
                        <div class="field-item"><strong>Norme comptable</strong><span>Referentiel et type d'etats financiers consolides.</span></div>
                        <div class="field-item"><strong>Devise</strong><span>Monnaie de presentation attendue pour les montants.</span></div>
                    </div>
                    <form id="filing-france-defaults-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="apply-filing-france-defaults">
                        <input type="hidden" name="step" value="filing-info">
                    </form>
                    <form id="filing-doc-ref-suggestion-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="apply-filing-doc-ref-suggestion">
                        <input type="hidden" name="step" value="filing-info">
                    </form>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="save-step">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <h3>Saisie du bloc FilingInfo</h3>
                        <div class="form-grid">
                            <div class="form-section-title">A. Entit&eacute; d&eacute;clarante</div>
                            <div class="form-field form-field-full">
                                <label for="filing-entity-name">Nom de l'entit&eacute; d&eacute;clarante <span class="required-marker">*</span></label>
                                <input id="filing-entity-name" name="filingInfo.filingEntity.name" type="text" value="<%= html(filingEntityName) %>">
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "FilingCE Name")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-tin">TIN / SIREN <span class="required-marker">*</span></label>
                                <input id="filing-entity-tin" name="filingInfo.filingEntity.tin" type="text" value="<%= html(filingEntityTin) %>">
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "TIN")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-tin-issued-by">TIN issuedBy</label>
                                <select id="filing-entity-tin-issued-by" name="filingInfo.filingEntity.tinIssuedBy">
                                    <option value="" <%= filingTinIssuedBy == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingTinIssuedBy != null && !containsOption(commonCountryCodes, filingTinIssuedBy)) { %>
                                        <option value="<%= html(filingTinIssuedBy) %>" selected><%= html(filingTinIssuedBy) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : commonCountryCodes) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingTinIssuedBy, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "TIN issuedBy")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-tin-issued-by-free">TIN issuedBy libre</label>
                                <input id="filing-entity-tin-issued-by-free" name="filingInfo.filingEntity.tinIssuedByFree" type="text" maxlength="2" value="">
                                <span class="field-help">A utiliser si le pays attendu n'apparait pas dans la liste.</span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-tin-type">TypeOfTIN</label>
                                <select id="filing-entity-tin-type" name="filingInfo.filingEntity.tinType">
                                    <option value="" <%= filingTinType == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingTinType != null && !containsOption(tinTypeOptions, filingTinType)) { %>
                                        <option value="<%= html(filingTinType) %>" selected><%= html(filingTinType) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : tinTypeOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingTinType, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "TypeOfTIN")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-residence-country">Pays de r&eacute;sidence <span class="required-marker">*</span></label>
                                <select id="filing-entity-residence-country" name="filingInfo.filingEntity.residenceCountryCode">
                                    <option value="" <%= filingResidenceCountry == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingResidenceCountry != null && !containsOption(commonCountryCodes, filingResidenceCountry)) { %>
                                        <option value="<%= html(filingResidenceCountry) %>" selected><%= html(filingResidenceCountry) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : commonCountryCodes) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingResidenceCountry, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "ResCountryCode")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-residence-country-free">Pays de r&eacute;sidence libre</label>
                                <input id="filing-entity-residence-country-free" name="filingInfo.filingEntity.residenceCountryCodeFree" type="text" maxlength="2" value="">
                                <span class="field-help">A utiliser si le pays attendu n'apparait pas dans la liste.</span>
                            </div>
                            <div class="form-field">
                                <label for="filing-entity-role">R&ocirc;le <span class="required-marker">*</span></label>
                                <select id="filing-entity-role" name="filingInfo.filingEntity.role">
                                    <option value="" <%= filingRole == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingRole != null && !containsOption(filingEntityRoleOptions, filingRole)) { %>
                                        <option value="<%= html(filingRole) %>" selected><%= html(filingRole) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : filingEntityRoleOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingRole, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "Role")) %></span>
                            </div>
                            <div class="message-ref-guidance form-field-full">
                                <p><strong>Aide SIREN / TIN fran&ccedil;ais</strong></p>
                                <p>Pour une entit&eacute; fran&ccedil;aise disposant d'un SIREN, le TIN doit contenir ce SIREN, <code>TIN issuedBy</code> doit valoir <code>FR</code> et <code>TypeOfTIN</code> doit valoir <code>GIR3001</code>.</p>
                                <div class="inline-actions">
                                    <button class="button button-secondary" type="submit" form="filing-france-defaults-form">Appliquer les valeurs France</button>
                                </div>
                            </div>
                            <div class="form-section-title">B. Groupe</div>
                            <div class="form-field form-field-full">
                                <label for="filing-mne-group-name">Nom du groupe MNE <span class="required-marker">*</span></label>
                                <input id="filing-mne-group-name" name="filingInfo.mneGroupName" type="text" value="<%= html(filingInfo != null ? filingInfo.getMneGroupName() : null) %>">
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "NameMNE")) %></span>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="filing-additional-info">AdditionalInfo</label>
                                <textarea id="filing-additional-info" name="filingInfo.additionalInfo"><%= html(filingInfo != null ? filingInfo.getAdditionalInfo() : null) %></textarea>
                                <span class="field-help">Informations complementaires utiles a la comprehension du bloc FilingInfo.</span>
                            </div>
                            <div class="form-section-title">C. P&eacute;riode fiscale</div>
                            <div class="form-field">
                                <label for="filing-period-start">Date de d&eacute;but <span class="required-marker">*</span></label>
                                <input id="filing-period-start" name="filingInfo.period.startDate" type="date" value="<%= html(dateValue(filingPeriod != null ? filingPeriod.getStartDate() : null)) %>">
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "Period Start/End")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-period-end">Date de fin <span class="required-marker">*</span></label>
                                <input id="filing-period-end" name="filingInfo.period.endDate" type="date" value="<%= html(dateValue(filingPeriod != null ? filingPeriod.getEndDate() : null)) %>">
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "Period Start/End")) %></span>
                            </div>
                            <div class="message-ref-guidance form-field-full">
                                <p>Le ReportingPeriod du MessageSpec doit correspondre &agrave; la p&eacute;riode d&eacute;clarative. Pensez &agrave; v&eacute;rifier l'&eacute;tape MessageSpec apr&egrave;s avoir renseign&eacute; la date de fin d'exercice.</p>
                            </div>
                            <div class="form-section-title">D. Informations comptables</div>
                            <div class="form-field">
                                <label for="filing-cfs-type">Type d'&eacute;tats financiers consolid&eacute;s <span class="required-marker">*</span></label>
                                <select id="filing-cfs-type" name="filingInfo.accountingInfo.consolidatedFinancialStatementType" required>
                                    <option value="" <%= filingCfsType == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingCfsType != null && !containsOption(cfsOfUpeOptions, filingCfsType)) { %>
                                        <option value="<%= html(filingCfsType) %>" selected><%= html(filingCfsType) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : cfsOfUpeOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingCfsType, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "CFSofUPE")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-accounting-standard">Norme comptable <span class="required-marker">*</span></label>
                                <input id="filing-accounting-standard" name="filingInfo.accountingInfo.financialAccountingStandard" type="text" maxlength="200" value="<%= html(accountingInfo != null ? accountingInfo.getFinancialAccountingStandard() : null) %>" required>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "FAS")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-currency">Devise <span class="required-marker">*</span></label>
                                <select id="filing-currency" name="filingInfo.accountingInfo.currencyCode">
                                    <option value="" <%= filingCurrency == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingCurrency != null && !containsOption(commonCurrencyCodes, filingCurrency)) { %>
                                        <option value="<%= html(filingCurrency) %>" selected><%= html(filingCurrency) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : commonCurrencyCodes) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingCurrency, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "Accounting Currency")) %></span>
                            </div>
                            <div class="form-field">
                                <label for="filing-currency-free">Devise libre</label>
                                <input id="filing-currency-free" name="filingInfo.accountingInfo.currencyCodeFree" type="text" maxlength="3" value="">
                                <span class="field-help">A utiliser si la devise attendue n'apparait pas dans la liste.</span>
                            </div>
                            <div class="form-section-title">E. R&eacute;f&eacute;rences documentaires FilingInfo</div>
                            <div class="form-field">
                                <label for="filing-doc-type-indic">DocTypeIndic <span class="required-marker">*</span></label>
                                <select id="filing-doc-type-indic" name="filingInfo.docSpec.docTypeIndic">
                                    <option value="" <%= filingDocTypeIndic == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (filingDocTypeIndic != null && !containsOption(docTypeIndicOptions, filingDocTypeIndic)) { %>
                                        <option value="<%= html(filingDocTypeIndic) %>" selected><%= html(filingDocTypeIndic) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : docTypeIndicOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(filingDocTypeIndic, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                                <span class="field-help">OECD1 correspond aux nouvelles donn&eacute;es.</span>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="filing-doc-ref-id">DocRefId <span class="required-marker">*</span></label>
                                <input id="filing-doc-ref-id" name="filingInfo.docSpec.docRefId" type="text" maxlength="200" value="<%= html(filingDocSpec != null ? filingDocSpec.getDocRefId() : null) %>">
                                <div class="message-ref-guidance">
                                    <p><strong>Format attendu pour un d&eacute;p&ocirc;t France :</strong> FRYYYYSIRENX.</p>
                                    <p><%= html(filingDocRefIdExplanation) %></p>
                                    <% if (suggestedFilingDocRefId != null && !suggestedFilingDocRefId.isBlank()) { %>
                                        <p><strong>Suggestion :</strong> <span class="suggestion-value"><%= html(suggestedFilingDocRefId) %></span></p>
                                    <% } %>
                                    <p>La suggestion utilise ReportingPeriod si disponible, sinon la date de fin de p&eacute;riode du bloc FilingInfo.</p>
                                </div>
                                <div class="suggestion-box">
                                    <span class="suggestion-text">
                                        <%= canSuggestFilingDocRefId ? "La reference suggeree peut etre appliquee ou modifiee manuellement." : html(filingDocRefIdExplanation) %>
                                    </span>
                                    <button class="button button-secondary" type="submit" form="filing-doc-ref-suggestion-form" <%= canSuggestFilingDocRefId ? "" : "disabled" %>>Utiliser DocRefId sugg&eacute;r&eacute;</button>
                                </div>
                                <span class="field-help"><%= html(helpText(filingInfoHelp, "DocRefId")) %></span>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="filing-corr-doc-ref-id">CorrDocRefId</label>
                                <input id="filing-corr-doc-ref-id" name="filingInfo.docSpec.corrDocRefId" type="text" maxlength="200" value="<%= html(filingDocSpec != null ? filingDocSpec.getCorrDocRefId() : null) %>">
                                <span class="field-help">A renseigner uniquement en cas de correction ou suppression d'un document deja transmis.</span>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="button button-primary" type="submit">Enregistrer ce bloc</button>
                        </div>
                    </form>
                    <aside class="diagnostic-panel" aria-labelledby="filing-info-diagnostic-title">
                        <h3 id="filing-info-diagnostic-title">&Eacute;tat du bloc FilingInfo</h3>
                        <div class="diagnostic-grid">
                            <div class="diagnostic-item"><span class="diagnostic-label">Complet</span><span class="diagnostic-value"><%= filingInfo != null && filingInfo.isComplete() ? "oui" : "non" %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Entit&eacute; d&eacute;clarante</span><span class="diagnostic-value"><%= html(displayValue(filingEntityName)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">SIREN / TIN</span><span class="diagnostic-value"><%= html(displayValue(filingEntityTin)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Pays de r&eacute;sidence</span><span class="diagnostic-value"><%= html(displayValue(filingResidenceCountry)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">R&ocirc;le</span><span class="diagnostic-value"><%= html(displayValue(filingRole)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Groupe</span><span class="diagnostic-value"><%= html(displayValue(filingInfo != null ? filingInfo.getMneGroupName() : null)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">P&eacute;riode</span><span class="diagnostic-value"><%= html(displayValue(periodDisplay(filingPeriod))) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">Devise</span><span class="diagnostic-value"><%= html(displayValue(filingCurrency)) %></span></div>
                            <div class="diagnostic-item"><span class="diagnostic-label">DocRefId</span><span class="diagnostic-value"><%= html(displayValue(filingDocSpec != null ? filingDocSpec.getDocRefId() : null)) %></span></div>
                        </div>
                    </aside>
                <% } else if (currentStep == GlobeWorkflowStep.GENERAL_SECTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite mere ultime</strong><span>Identification de l'UPE et statuts GloBE applicables.</span></div>
                        <div class="field-item"><strong>Entites constitutives</strong><span>Liste des entites du groupe et leurs liens de detention.</span></div>
                        <div class="field-item"><strong>Entites exclues</strong><span>Entites hors perimetre et motifs d'exclusion.</span></div>
                        <div class="field-item"><strong>Changements de structure</strong><span>Evenements de detention ou de structure depuis l'exercice precedent.</span></div>
                    </div>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="save-step">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <h3>Saisie minimale du bloc GeneralSection</h3>
                        <div class="form-grid">
                            <div class="form-field">
                                <label for="general-doc-type-indic">DocTypeIndic</label>
                                <input id="general-doc-type-indic" name="generalSection.docSpec.docTypeIndic" type="text" value="<%= html(generalDocSpec != null ? generalDocSpec.getDocTypeIndic() : null) %>">
                            </div>
                            <div class="form-field">
                                <label for="general-doc-ref-id">DocRefId</label>
                                <input id="general-doc-ref-id" name="generalSection.docSpec.docRefId" type="text" value="<%= html(generalDocSpec != null ? generalDocSpec.getDocRefId() : null) %>">
                            </div>
                            <div class="form-field">
                                <label for="general-corr-doc-ref-id">CorrDocRefId</label>
                                <input id="general-corr-doc-ref-id" name="generalSection.docSpec.corrDocRefId" type="text" value="<%= html(generalDocSpec != null ? generalDocSpec.getCorrDocRefId() : null) %>">
                            </div>
                            <div class="form-field">
                                <label for="general-recipient-jurisdictions">RecJurCode</label>
                                <input id="general-recipient-jurisdictions" name="recipientJurisdictionCodes" type="text" value="<%= html(commaSeparated(generalSection != null ? generalSection.getRecipientJurisdictionCodes() : null)) %>">
                            </div>
                            <div class="form-field form-field-full">
                                <label for="general-unreported-changes">UnreportedChangesInCorporateStructure</label>
                                <select id="general-unreported-changes" name="generalSection.unreportedChangesInCorporateStructure">
                                    <option value="" <%= generalSection == null || generalSection.getUnreportedChangesInCorporateStructure() == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <option value="true" <%= generalSection != null && Boolean.TRUE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Oui</option>
                                    <option value="false" <%= generalSection != null && Boolean.FALSE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Non</option>
                                </select>
                            </div>
                            <div class="form-field form-field-full">
                                <label for="general-additional-info">AdditionalInfo</label>
                                <textarea id="general-additional-info" name="generalSection.additionalInfo"><%= html(generalSection != null ? generalSection.getAdditionalInfo() : null) %></textarea>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="button button-primary" type="submit">Enregistrer ce bloc</button>
                        </div>
                    </form>
                <% } else if (currentStep == GlobeWorkflowStep.SUMMARY) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Synthese par juridiction</strong><span>Donnees agregees par pays ou sous-groupe.</span></div>
                        <div class="field-item"><strong>Droits a taxer</strong><span>Juridictions disposant de droits d'imposition.</span></div>
                        <div class="field-item"><strong>Regimes de protection</strong><span>Safe harbours et exclusions applicables.</span></div>
                        <div class="field-item"><strong>Tranches d'impot complementaire</strong><span>Fourchettes QDMTT, GloBE et domestic top-up tax.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.JURISDICTION_SECTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Regimes de protection</strong><span>Choix et justification des regimes applicables.</span></div>
                        <div class="field-item"><strong>Calcul ETR</strong><span>Base de calcul du taux effectif d'imposition.</span></div>
                        <div class="field-item"><strong>Impots couverts</strong><span>Montants fiscaux retenus dans la juridiction.</span></div>
                        <div class="field-item"><strong>Impot complementaire</strong><span>Calcul et ventilation du top-up tax.</span></div>
                        <div class="field-item"><strong>Allocation</strong><span>Repartition entre entites ou mecanismes applicables.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.UTPR_ATTRIBUTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Attribution RBII / UTPR</strong><span>Parametres d'attribution de l'impot complementaire.</span></div>
                        <div class="field-item"><strong>Juridictions</strong><span>Pays concernes par l'allocation UTPR.</span></div>
                        <div class="field-item"><strong>Pourcentages</strong><span>Pourcentages UTPR retenus pour chaque juridiction.</span></div>
                        <div class="field-item"><strong>Montants alloues</strong><span>Montants entrants, attribues et reportes.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.REVIEW) { %>
                    <p class="step-summary" style="margin-top: 16px;">
                        Relecture generale du brouillon avant la preparation de l'export. Les messages de validation
                        affiches ci-dessous seront enrichis lorsque les formulaires detailles seront ajoutes.
                    </p>
                    <div class="draft-stats">
                        <div class="stat"><span class="stat-value"><%= summaryCount %></span><span class="stat-label">Syntheses</span></div>
                        <div class="stat"><span class="stat-value"><%= jurisdictionCount %></span><span class="stat-label">Sections juridiction</span></div>
                        <div class="stat"><span class="stat-value"><%= utprCount %></span><span class="stat-label">Blocs UTPR</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.EXPORT) { %>
                    <div class="field-grid">
                        <div class="field-item">
                            <strong>Export XML</strong>
                            <span>La generation du fichier XML sera disponible ulterieurement.</span>
                        </div>
                        <div class="field-item">
                            <strong>Controle prealable</strong>
                            <span>Le brouillon devra etre complet et valide avant tout export.</span>
                        </div>
                    </div>
                <% } %>

                <div class="step-actions" aria-label="Navigation">
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="previous">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-secondary" type="submit" <%= canGoPrevious ? "" : "disabled" %>>Pr&eacute;c&eacute;dent</button>
                    </form>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="next">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-primary" type="submit" <%= canGoNext ? "" : "disabled" %>>Suivant</button>
                    </form>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="validate">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-secondary" type="submit">Valider le brouillon</button>
                    </form>
                </div>
            </section>

            <section class="messages-panel" aria-labelledby="validation-title">
                <h2 id="validation-title">Messages de validation</h2>
                <% if (validationResult == null || !validationResult.hasMessages()) { %>
                    <div class="empty-state">Aucun message de validation pour le bloc courant.</div>
                <% } else { %>
                    <ul class="messages-list">
                        <% for (ValidationMessage message : validationResult.getMessages()) { %>
                            <li class="validation-message <%= validationClass(message.getSeverity()) %>">
                                <span class="message-severity"><%= html(message.getSeverity()) %></span>
                                <p class="message-text"><%= html(message.getMessage()) %></p>
                                <% if (message.getFieldPath() != null && !message.getFieldPath().isBlank()) { %>
                                    <div class="message-path"><%= html(message.getFieldPath()) %></div>
                                <% } %>
                            </li>
                        <% } %>
                    </ul>
                <% } %>
            </section>
        </main>
    </div>
</div>
</body>
</html>
