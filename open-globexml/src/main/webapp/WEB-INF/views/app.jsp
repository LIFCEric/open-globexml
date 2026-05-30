<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.openglobexml.model.AccountingInfo" %>
<%@ page import="fr.openglobexml.model.ConstituentEntity" %>
<%@ page import="fr.openglobexml.model.DocSpec" %>
<%@ page import="fr.openglobexml.model.EntityIdentification" %>
<%@ page import="fr.openglobexml.model.ExcludedEntity" %>
<%@ page import="fr.openglobexml.model.FilingEntity" %>
<%@ page import="fr.openglobexml.model.FilingInfo" %>
<%@ page import="fr.openglobexml.model.GeneralSection" %>
<%@ page import="fr.openglobexml.model.GlobeReturn" %>
<%@ page import="fr.openglobexml.model.MessageSpec" %>
<%@ page import="fr.openglobexml.model.Ownership" %>
<%@ page import="fr.openglobexml.model.OwnershipChange" %>
<%@ page import="fr.openglobexml.model.PreOwnership" %>
<%@ page import="fr.openglobexml.model.Qiir" %>
<%@ page import="fr.openglobexml.model.QiirException" %>
<%@ page import="fr.openglobexml.model.Qutpr" %>
<%@ page import="fr.openglobexml.model.ReportingPeriod" %>
<%@ page import="fr.openglobexml.model.Tin" %>
<%@ page import="fr.openglobexml.model.Upe" %>
<%@ page import="fr.openglobexml.service.reference.ReferenceOption" %>
<%@ page import="fr.openglobexml.service.validation.ValidationMessage" %>
<%@ page import="fr.openglobexml.service.validation.ValidationResult" %>
<%@ page import="fr.openglobexml.service.validation.ValidationSeverity" %>
<%@ page import="fr.openglobexml.service.workflow.GlobeWorkflowStep" %>
<%@ page import="java.math.BigDecimal" %>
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

    private String selected(Boolean currentValue, boolean optionValue) {
        if (currentValue == null) {
            return "";
        }
        return currentValue.booleanValue() == optionValue ? "selected" : "";
    }

    private String percentageDisplay(BigDecimal value) {
        if (value == null) {
            return "";
        }
        return value.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
    }

    private Tin primaryTin(EntityIdentification identification) {
        if (identification == null || identification.getTins() == null || identification.getTins().isEmpty()) {
            return null;
        }
        return identification.getTins().get(0);
    }

    private String tinValue(Tin tin) {
        return tin != null ? tin.getValue() : null;
    }

    private String tinIssuedBy(Tin tin) {
        return tin != null ? tin.getIssuedBy() : null;
    }

    private String tinType(Tin tin) {
        return tin != null ? tin.getTypeOfTin() : null;
    }

    private String entitySummaryName(EntityIdentification identification) {
        if (identification == null || identification.getName() == null || identification.getName().isBlank()) {
            return "Sans nom";
        }
        return identification.getName();
    }

    private String tinSummary(Tin tin) {
        if (tin == null || tin.getValue() == null || tin.getValue().isBlank()) {
            return "TIN non renseigne";
        }
        return tin.getValue();
    }

    private String countrySummary(EntityIdentification identification) {
        if (identification == null
                || identification.getResidenceCountryCodes() == null
                || identification.getResidenceCountryCodes().isEmpty()) {
            return "pays non renseigne";
        }
        return commaSeparated(identification.getResidenceCountryCodes());
    }

    private String countLabel(String singular, String plural, int count) {
        return count + " " + (count > 1 ? plural : singular);
    }

    private String completionBadge(boolean complete) {
        return complete
                ? "<span class=\"accordion-badge accordion-badge-complete\">Complet</span>"
                : "<span class=\"accordion-badge accordion-badge-incomplete\">A completer</span>";
    }

    private String optionalBadge(boolean hasValue) {
        return hasValue
                ? completionBadge(true)
                : "<span class=\"accordion-badge accordion-badge-optional\">Optionnel</span>";
    }

    private String validationBadge(ValidationResult validationResult, String fieldPrefix, boolean complete) {
        if (hasValidationError(validationResult, fieldPrefix)) {
            return "<span class=\"accordion-badge accordion-badge-error\">Erreur</span>";
        }
        return completionBadge(complete);
    }

    private boolean hasValidationError(ValidationResult validationResult, String fieldPrefix) {
        if (validationResult == null || fieldPrefix == null || !validationResult.hasMessages()) {
            return false;
        }
        for (ValidationMessage message : validationResult.getMessages()) {
            if (message == null
                    || (message.getSeverity() != ValidationSeverity.ERROR
                            && message.getSeverity() != ValidationSeverity.BLOCKING)
                    || message.getFieldPath() == null) {
                continue;
            }
            if (message.getFieldPath().startsWith(fieldPrefix)) {
                return true;
            }
        }
        return false;
    }

    private String detailsOpen(boolean shouldOpen) {
        return shouldOpen ? "open" : "";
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
    List<ReferenceOption> rulesOptions = (List<ReferenceOption>) request.getAttribute("rulesOptions");
    if (rulesOptions == null) {
        rulesOptions = Collections.emptyList();
    }
    List<ReferenceOption> globeStatusOptions = (List<ReferenceOption>) request.getAttribute("globeStatusOptions");
    if (globeStatusOptions == null) {
        globeStatusOptions = Collections.emptyList();
    }
    List<ReferenceOption> ownershipTypeOptions = (List<ReferenceOption>) request.getAttribute("ownershipTypeOptions");
    if (ownershipTypeOptions == null) {
        ownershipTypeOptions = Collections.emptyList();
    }
    List<ReferenceOption> excludedUpeStatusOptions =
            (List<ReferenceOption>) request.getAttribute("excludedUpeStatusOptions");
    if (excludedUpeStatusOptions == null) {
        excludedUpeStatusOptions = Collections.emptyList();
    }
    List<ReferenceOption> excludedEntityTypeOptions =
            (List<ReferenceOption>) request.getAttribute("excludedEntityTypeOptions");
    if (excludedEntityTypeOptions == null) {
        excludedEntityTypeOptions = Collections.emptyList();
    }
    List<ReferenceOption> popeIpeOptions = (List<ReferenceOption>) request.getAttribute("popeIpeOptions");
    if (popeIpeOptions == null) {
        popeIpeOptions = Collections.emptyList();
    }
    List<ReferenceOption> preGlobeStatusOptions =
            (List<ReferenceOption>) request.getAttribute("preGlobeStatusOptions");
    if (preGlobeStatusOptions == null) {
        preGlobeStatusOptions = Collections.emptyList();
    }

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

        .repeater-section {
            display: grid;
            grid-column: 1 / -1;
            gap: 12px;
            padding-top: 12px;
            border-top: 1px solid var(--color-line);
        }

        .repeater-header {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            align-items: center;
            justify-content: space-between;
        }

        .repeater-header h4,
        .entity-card h4,
        .nested-card h5 {
            margin: 0;
            font-size: 0.96rem;
        }

        .entity-card,
        .nested-card {
            display: grid;
            gap: 12px;
            padding: 14px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
        }

        .nested-card {
            background: #ffffff;
        }

        .accordion-stack {
            display: grid;
            grid-column: 1 / -1;
            gap: 12px;
        }

        .accordion {
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: #fbfcff;
            overflow: hidden;
        }

        .accordion[open] {
            background: #ffffff;
            box-shadow: 0 8px 22px rgba(23, 32, 51, 0.05);
        }

        .accordion-summary {
            display: flex;
            gap: 12px;
            align-items: center;
            justify-content: space-between;
            min-height: 54px;
            padding: 13px 14px;
            cursor: pointer;
            list-style: none;
        }

        .accordion-summary::-webkit-details-marker {
            display: none;
        }

        .accordion-summary::before {
            content: "+";
            flex: 0 0 auto;
            width: 22px;
            height: 22px;
            border: 1px solid var(--color-line);
            border-radius: 50%;
            color: var(--color-primary-dark);
            background: #ffffff;
            font-weight: 800;
            line-height: 20px;
            text-align: center;
        }

        .accordion[open] > .accordion-summary::before {
            content: "-";
        }

        .accordion-title {
            display: block;
            font-weight: 800;
            line-height: 1.25;
        }

        .accordion-subtitle {
            display: block;
            margin-top: 3px;
            color: var(--color-muted);
            font-size: 0.84rem;
            line-height: 1.35;
        }

        .accordion-meta {
            display: inline-flex;
            flex: 0 0 auto;
            flex-wrap: wrap;
            gap: 8px;
            align-items: center;
            justify-content: flex-end;
        }

        .accordion-body {
            display: grid;
            gap: 12px;
            padding: 0 14px 14px;
        }

        .accordion-badge {
            display: inline-flex;
            min-height: 26px;
            align-items: center;
            padding: 0 9px;
            border: 1px solid var(--color-line);
            border-radius: 999px;
            background: #ffffff;
            font-size: 0.76rem;
            font-weight: 800;
            white-space: nowrap;
        }

        .accordion-badge-complete {
            color: #17644f;
            border-color: #cfe5dc;
            background: #f2fbf7;
        }

        .accordion-badge-incomplete {
            color: var(--color-warning);
            border-color: #f2dfac;
            background: #fff9e8;
        }

        .accordion-badge-optional {
            color: var(--color-muted);
            border-color: var(--color-line);
            background: #f6f8fb;
        }

        .accordion-badge-error {
            color: var(--color-danger);
            border-color: #f1b8b3;
            background: #fff5f3;
        }

        .accordion-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            justify-content: flex-end;
            padding: 0 14px 12px;
        }

        .accordion-nested {
            background: #ffffff;
        }

        .accordion-controls {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            justify-content: flex-end;
            margin: 0 0 12px;
        }

        .mini-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 12px;
        }

        .card-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            justify-content: flex-end;
        }

        .chip-row {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }

        .chip {
            display: inline-flex;
            min-height: 28px;
            align-items: center;
            padding: 0 10px;
            border: 1px solid #cfe5dc;
            border-radius: 999px;
            color: #17644f;
            background: #f2fbf7;
            font-size: 0.82rem;
            font-weight: 800;
        }

        .inline-note,
        .empty-state-inline {
            padding: 10px 12px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            color: var(--color-muted);
            background: #ffffff;
            font-size: 0.86rem;
            line-height: 1.45;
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
            .mini-grid,
            .diagnostic-grid,
            .draft-stats {
                grid-template-columns: 1fr;
            }

            .accordion-summary {
                align-items: flex-start;
            }

            .accordion-meta {
                justify-content: flex-start;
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
                    <%
                        List<String> generalRecipients = generalSection != null
                                ? generalSection.getRecipientJurisdictionCodes()
                                : Collections.emptyList();
                        List<Upe> upes = generalSection != null
                                ? generalSection.getUltimateParentEntities()
                                : Collections.emptyList();
                        List<ConstituentEntity> constituentEntities = generalSection != null
                                ? generalSection.getConstituentEntities()
                                : Collections.emptyList();
                        List<ExcludedEntity> excludedEntities = generalSection != null
                                ? generalSection.getExcludedEntities()
                                : Collections.emptyList();
                        boolean hasIncompleteUpe = false;
                        if (upes != null) {
                            for (Upe item : upes) {
                                if (item == null || !item.isComplete()) {
                                    hasIncompleteUpe = true;
                                    break;
                                }
                            }
                        }
                        boolean hasIncompleteCe = false;
                        if (constituentEntities != null) {
                            for (ConstituentEntity item : constituentEntities) {
                                if (item == null || !item.isComplete()) {
                                    hasIncompleteCe = true;
                                    break;
                                }
                            }
                        }
                        boolean hasIncompleteExcludedEntity = false;
                        if (excludedEntities != null) {
                            for (ExcludedEntity item : excludedEntities) {
                                if (item == null || !item.isComplete()) {
                                    hasIncompleteExcludedEntity = true;
                                    break;
                                }
                            }
                        }
                        boolean generalDocComplete = generalDocSpec != null && generalDocSpec.isComplete();
                        boolean recipientsComplete = generalRecipients != null && !generalRecipients.isEmpty();
                        boolean upesComplete = upes != null && !upes.isEmpty() && !hasIncompleteUpe;
                        boolean cesComplete = constituentEntities == null || constituentEntities.isEmpty() || !hasIncompleteCe;
                        boolean excludedListComplete = excludedEntities == null || excludedEntities.isEmpty()
                                || !hasIncompleteExcludedEntity;
                    %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite mere ultime</strong><span>Identification de l'UPE et statuts GloBE applicables.</span></div>
                        <div class="field-item"><strong>Entites constitutives</strong><span>Liste des entites du groupe et leurs liens de detention.</span></div>
                        <div class="field-item"><strong>Entites exclues</strong><span>Entites hors perimetre et motifs d'exclusion.</span></div>
                        <div class="field-item"><strong>Changements de structure</strong><span>Evenements de detention ou de structure depuis l'exercice precedent.</span></div>
                    </div>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <h3>Informations generales / Perimetre du groupe</h3>
                        <datalist id="general-country-code-options">
                            <% for (ReferenceOption option : commonCountryCodes) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-rules-options">
                            <% for (ReferenceOption option : rulesOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-globe-status-options">
                            <% for (ReferenceOption option : globeStatusOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-pre-globe-status-options">
                            <% for (ReferenceOption option : preGlobeStatusOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-tin-type-options">
                            <% for (ReferenceOption option : tinTypeOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-ownership-type-options">
                            <% for (ReferenceOption option : ownershipTypeOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-excluded-upe-options">
                            <% for (ReferenceOption option : excludedUpeStatusOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-pope-ipe-options">
                            <% for (ReferenceOption option : popeIpeOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-excluded-entity-options">
                            <% for (ReferenceOption option : excludedEntityTypeOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>

                        <div class="accordion-controls" aria-label="Controle des accordions GeneralSection">
                            <button class="button button-secondary" type="button" id="general-accordion-expand">Tout ouvrir</button>
                            <button class="button button-secondary" type="button" id="general-accordion-collapse">Tout replier</button>
                        </div>

                        <div id="general-section-accordions" class="accordion-stack">
                            <details class="accordion" open data-keep-open="true">
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">References documentaires GeneralSection</span>
                                        <span class="accordion-subtitle">DocTypeIndic, DocRefId et CorrDocRefId</span>
                                    </span>
                                    <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.docSpec", generalDocComplete) %></span>
                                </summary>
                                <div class="accordion-body">
                                    <div class="mini-grid">
                                        <div class="form-field">
                                            <label for="general-doc-type-indic">DocTypeIndic <span class="required-marker">*</span></label>
                                            <%
                                                String generalDocTypeIndic = generalDocSpec != null ? generalDocSpec.getDocTypeIndic() : null;
                                            %>
                                            <select id="general-doc-type-indic" name="generalSection.docSpec.docTypeIndic">
                                                <option value="" <%= generalDocTypeIndic == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                                <% if (generalDocTypeIndic != null && !containsOption(docTypeIndicOptions, generalDocTypeIndic)) { %>
                                                    <option value="<%= html(generalDocTypeIndic) %>" selected><%= html(generalDocTypeIndic) %> - Valeur actuelle</option>
                                                <% } %>
                                                <% for (ReferenceOption option : docTypeIndicOptions) { %>
                                                    <option value="<%= html(option.getCode()) %>" <%= selected(generalDocTypeIndic, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                <% } %>
                                            </select>
                                        </div>
                                        <div class="form-field">
                                            <label for="general-doc-ref-id">DocRefId <span class="required-marker">*</span></label>
                                            <input id="general-doc-ref-id" name="generalSection.docSpec.docRefId" type="text" maxlength="200" value="<%= html(generalDocSpec != null ? generalDocSpec.getDocRefId() : null) %>">
                                        </div>
                                        <div class="form-field">
                                            <label for="general-corr-doc-ref-id">CorrDocRefId</label>
                                            <input id="general-corr-doc-ref-id" name="generalSection.docSpec.corrDocRefId" type="text" maxlength="200" value="<%= html(generalDocSpec != null ? generalDocSpec.getCorrDocRefId() : null) %>">
                                        </div>
                                    </div>
                                </div>
                            </details>

                            <details class="accordion" open data-keep-open="true">
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Juridictions destinataires</span>
                                        <span class="accordion-subtitle"><%= html(countLabel("juridiction", "juridictions", generalRecipients != null ? generalRecipients.size() : 0)) %></span>
                                    </span>
                                    <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.recipientJurisdictionCodes", recipientsComplete) %></span>
                                </summary>
                                <div class="accordion-body">
                                    <% if (generalRecipients == null || generalRecipients.isEmpty()) { %>
                                        <div class="empty-state-inline">Aucune juridiction destinataire n'est encore renseignee.</div>
                                    <% } else { %>
                                        <div class="chip-row">
                                            <% for (String recipient : generalRecipients) { %>
                                                <span class="chip"><%= html(recipient) %></span>
                                            <% } %>
                                        </div>
                                    <% } %>
                                    <div class="form-field">
                                        <label for="general-recipient-jurisdictions">RecJurCode <span class="required-marker">*</span></label>
                                        <input id="general-recipient-jurisdictions" name="generalSection.recipientJurisdictionCodes" type="text" maxlength="200" value="<%= html(commaSeparated(generalRecipients)) %>" list="general-country-code-options">
                                        <span class="field-help">Plusieurs juridictions peuvent etre saisies avec des virgules, par exemple FR,DE,IT.</span>
                                    </div>
                                </div>
                            </details>

                            <details class="accordion" <%= detailsOpen(upes == null || upes.isEmpty() || hasIncompleteUpe) %>>
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Entites meres ultimes</span>
                                        <span class="accordion-subtitle"><%= html(countLabel("UPE", "UPE", upes != null ? upes.size() : 0)) %></span>
                                    </span>
                                    <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.ultimateParentEntities", upesComplete) %></span>
                                </summary>
                                <div class="accordion-actions">
                                    <button class="button button-secondary" type="submit" name="action" value="add-upe">Ajouter une UPE</button>
                                </div>
                                <div class="accordion-body">
                                    <% if (upes == null || upes.isEmpty()) { %>
                                        <div class="empty-state-inline">Aucune UPE n'est encore creee.</div>
                                    <% } else {
                                        boolean openedIncompleteUpe = false;
                                        for (int i = 0; i < upes.size(); i++) {
                                            Upe upe = upes.get(i);
                                            EntityIdentification upeId = upe != null ? upe.getIdentification() : null;
                                            Tin upeTin = primaryTin(upeId);
                                            String upePrefix = "generalSection.ultimateParentEntities[" + i + "]";
                                            boolean upeComplete = upe != null && upe.isComplete();
                                            boolean openUpe = !upeComplete && !openedIncompleteUpe;
                                            openedIncompleteUpe = openedIncompleteUpe || openUpe;
                                            String upeTypeLabel = Boolean.TRUE.equals(upe != null ? upe.getExcludedEntity() : null)
                                                    ? "ExcludedUPE"
                                                    : Boolean.FALSE.equals(upe != null ? upe.getExcludedEntity() : null)
                                                            ? "OtherUPE"
                                                            : "Type non renseigne";
                                    %>
                                        <details class="accordion entity-accordion accordion-nested" <%= detailsOpen(openUpe) %>>
                                            <summary class="accordion-summary">
                                                <span>
                                                    <span class="accordion-title">UPE <%= i + 1 %> &mdash; <%= html(entitySummaryName(upeId)) %> &mdash; <%= html(tinSummary(upeTin)) %></span>
                                                    <span class="accordion-subtitle"><%= html(upeTypeLabel) %></span>
                                                </span>
                                                <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.ultimateParentEntities[" + i + "]", upeComplete) %></span>
                                            </summary>
                                            <div class="accordion-actions">
                                                <button class="button button-danger" type="submit" name="action" value="remove-upe:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="accordion-body">
                                                <div class="mini-grid">
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-choice">Type UPE</label>
                                                        <select id="upe-<%= i %>-choice" name="<%= upePrefix %>.excludedEntity">
                                                            <option value="" <%= upe == null || upe.getExcludedEntity() == null ? "selected" : "" %>>Non renseigne</option>
                                                            <option value="false" <%= selected(upe != null ? upe.getExcludedEntity() : null, false) %>>OtherUPE</option>
                                                            <option value="true" <%= selected(upe != null ? upe.getExcludedEntity() : null, true) %>>ExcludedUPE</option>
                                                        </select>
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-excluded-status">ExcludedUPEStatus</label>
                                                        <input id="upe-<%= i %>-excluded-status" name="<%= upePrefix %>.excludedUpeStatus" type="text" maxlength="20" value="<%= html(upe != null ? upe.getExcludedUpeStatus() : null) %>" list="general-excluded-upe-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-art1035">Art10.3.5</label>
                                                        <input id="upe-<%= i %>-art1035" name="<%= upePrefix %>.article1035JurisdictionCode" type="text" maxlength="2" value="<%= html(upe != null ? upe.getArticle1035JurisdictionCode() : null) %>" list="general-country-code-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-name">Name <span class="required-marker">*</span></label>
                                                        <input id="upe-<%= i %>-name" name="<%= upePrefix %>.identification.name" type="text" maxlength="200" value="<%= html(upeId != null ? upeId.getName() : null) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-residence">ResCountryCode</label>
                                                        <input id="upe-<%= i %>-residence" name="<%= upePrefix %>.identification.residenceCountryCodes" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getResidenceCountryCodes() : null)) %>" list="general-country-code-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-tin">TIN <span class="required-marker">*</span></label>
                                                        <input id="upe-<%= i %>-tin" name="<%= upePrefix %>.identification.tins[0].value" type="text" maxlength="200" value="<%= html(tinValue(upeTin)) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-tin-issued-by">TIN issuedBy</label>
                                                        <input id="upe-<%= i %>-tin-issued-by" name="<%= upePrefix %>.identification.tins[0].issuedBy" type="text" maxlength="2" value="<%= html(tinIssuedBy(upeTin)) %>" list="general-country-code-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-tin-type">TypeOfTIN</label>
                                                        <input id="upe-<%= i %>-tin-type" name="<%= upePrefix %>.identification.tins[0].typeOfTin" type="text" maxlength="20" value="<%= html(tinType(upeTin)) %>" list="general-tin-type-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-rules">Rules</label>
                                                        <input id="upe-<%= i %>-rules" name="<%= upePrefix %>.identification.rules" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getRules() : null)) %>" list="general-rules-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="upe-<%= i %>-globe-status">GlobeStatus</label>
                                                        <input id="upe-<%= i %>-globe-status" name="<%= upePrefix %>.identification.globeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getGlobeStatuses() : null)) %>" list="general-globe-status-options">
                                                    </div>
                                                </div>
                                            </div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>

                            <details class="accordion" <%= detailsOpen(constituentEntities == null || constituentEntities.isEmpty() || hasIncompleteCe) %>>
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Entites constitutives et membres de JV Group</span>
                                        <span class="accordion-subtitle"><%= html(countLabel("CE", "CE", constituentEntities != null ? constituentEntities.size() : 0)) %></span>
                                    </span>
                                    <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.constituentEntities", cesComplete) %></span>
                                </summary>
                                <div class="accordion-actions">
                                    <button class="button button-secondary" type="submit" name="action" value="add-ce">Ajouter une CE</button>
                                </div>
                                <div class="accordion-body">
                                    <% if (constituentEntities == null || constituentEntities.isEmpty()) { %>
                                        <div class="empty-state-inline">Aucune entite constitutive n'est encore creee.</div>
                                    <% } else {
                                        boolean openedIncompleteCe = false;
                                        for (int i = 0; i < constituentEntities.size(); i++) {
                                            ConstituentEntity ce = constituentEntities.get(i);
                                            EntityIdentification ceId = ce != null ? ce.getIdentification() : null;
                                            Tin ceTin = primaryTin(ceId);
                                            String cePrefix = "generalSection.constituentEntities[" + i + "]";
                                            List<Ownership> ownerships = ce != null ? ce.getOwnerships() : Collections.emptyList();
                                            List<OwnershipChange> changes = ce != null ? ce.getOwnershipChanges() : Collections.emptyList();
                                            Qiir qiir = ce != null ? ce.getQiir() : null;
                                            QiirException qiirException = qiir != null ? qiir.getException() : null;
                                            Tin qiirTin = qiirException != null ? qiirException.getTin() : null;
                                            Qutpr qutpr = ce != null ? ce.getQutpr() : null;
                                            boolean ceComplete = ce != null && ce.isComplete();
                                            boolean openCe = !ceComplete && !openedIncompleteCe;
                                            openedIncompleteCe = openedIncompleteCe || openCe;
                                            int ownershipCount = ownerships != null ? ownerships.size() : 0;
                                    %>
                                        <details class="accordion entity-accordion accordion-nested" <%= detailsOpen(openCe) %>>
                                            <summary class="accordion-summary">
                                                <span>
                                                    <span class="accordion-title">CE <%= i + 1 %> &mdash; <%= html(entitySummaryName(ceId)) %> &mdash; <%= html(tinSummary(ceTin)) %></span>
                                                    <span class="accordion-subtitle"><%= html(countrySummary(ceId)) %> &mdash; <%= html(countLabel("detention", "detentions", ownershipCount)) %></span>
                                                </span>
                                                <span class="accordion-meta"><%= validationBadge(validationResult, "generalSection.constituentEntities[" + i + "]", ceComplete) %></span>
                                            </summary>
                                            <div class="accordion-actions">
                                                <button class="button button-danger" type="submit" name="action" value="remove-ce:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="accordion-body">
                                                <div class="mini-grid">
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-name">Name <span class="required-marker">*</span></label>
                                                        <input id="ce-<%= i %>-name" name="<%= cePrefix %>.identification.name" type="text" maxlength="200" value="<%= html(ceId != null ? ceId.getName() : null) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-residence">ResCountryCode</label>
                                                        <input id="ce-<%= i %>-residence" name="<%= cePrefix %>.identification.residenceCountryCodes" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getResidenceCountryCodes() : null)) %>" list="general-country-code-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-tin">TIN <span class="required-marker">*</span></label>
                                                        <input id="ce-<%= i %>-tin" name="<%= cePrefix %>.identification.tins[0].value" type="text" maxlength="200" value="<%= html(tinValue(ceTin)) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-tin-issued-by">TIN issuedBy</label>
                                                        <input id="ce-<%= i %>-tin-issued-by" name="<%= cePrefix %>.identification.tins[0].issuedBy" type="text" maxlength="2" value="<%= html(tinIssuedBy(ceTin)) %>" list="general-country-code-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-tin-type">TypeOfTIN</label>
                                                        <input id="ce-<%= i %>-tin-type" name="<%= cePrefix %>.identification.tins[0].typeOfTin" type="text" maxlength="20" value="<%= html(tinType(ceTin)) %>" list="general-tin-type-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-rules">Rules</label>
                                                        <input id="ce-<%= i %>-rules" name="<%= cePrefix %>.identification.rules" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getRules() : null)) %>" list="general-rules-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-globe-status">GlobeStatus</label>
                                                        <input id="ce-<%= i %>-globe-status" name="<%= cePrefix %>.identification.globeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getGlobeStatuses() : null)) %>" list="general-globe-status-options">
                                                    </div>
                                                </div>

                                                <%
                                                    boolean hasIncompleteOwnership = ownerships == null || ownerships.isEmpty();
                                                    if (ownerships != null) {
                                                        for (Ownership ownership : ownerships) {
                                                            if (ownership == null || !ownership.isComplete()) {
                                                                hasIncompleteOwnership = true;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                %>
                                                <details class="accordion accordion-nested" <%= detailsOpen(hasIncompleteOwnership) %>>
                                                    <summary class="accordion-summary">
                                                        <span>
                                                            <span class="accordion-title">Detentions</span>
                                                            <span class="accordion-subtitle"><%= html(countLabel("detention", "detentions", ownershipCount)) %></span>
                                                        </span>
                                                        <span class="accordion-meta"><%= validationBadge(validationResult, cePrefix + ".ownerships", !hasIncompleteOwnership) %></span>
                                                    </summary>
                                                    <div class="accordion-actions">
                                                        <button class="button button-secondary" type="submit" name="action" value="add-ownership:<%= i %>">Ajouter une detention</button>
                                                    </div>
                                                    <div class="accordion-body">
                                                        <% if (ownerships == null || ownerships.isEmpty()) { %>
                                                            <div class="empty-state-inline">Aucune detention n'est encore renseignee pour cette CE.</div>
                                                        <% } else {
                                                            boolean openedIncompleteOwnership = false;
                                                            for (int j = 0; j < ownerships.size(); j++) {
                                                                Ownership ownership = ownerships.get(j);
                                                                Tin ownerTin = ownership != null ? ownership.getOwnerTinDetail() : null;
                                                                String ownershipPrefix = cePrefix + ".ownerships[" + j + "]";
                                                                boolean ownershipComplete = ownership != null && ownership.isComplete();
                                                                boolean openOwnership = !ownershipComplete && !openedIncompleteOwnership;
                                                                openedIncompleteOwnership = openedIncompleteOwnership || openOwnership;
                                                                String ownershipType = ownership != null && ownership.getOwnershipType() != null ? ownership.getOwnershipType() : "type non renseigne";
                                                        %>
                                                            <details class="accordion accordion-nested" <%= detailsOpen(openOwnership) %>>
                                                                <summary class="accordion-summary">
                                                                    <span>
                                                                        <span class="accordion-title">Detention <%= j + 1 %> &mdash; <%= html(ownershipType) %> &mdash; <%= html(tinSummary(ownerTin)) %></span>
                                                                        <span class="accordion-subtitle"><%= html(percentageDisplay(ownership != null ? ownership.getOwnershipPercentage() : null)) %>%</span>
                                                                    </span>
                                                                    <span class="accordion-meta"><%= validationBadge(validationResult, ownershipPrefix, ownershipComplete) %></span>
                                                                </summary>
                                                                <div class="accordion-actions">
                                                                    <button class="button button-danger" type="submit" name="action" value="remove-ownership:<%= i %>:<%= j %>">Supprimer</button>
                                                                </div>
                                                                <div class="accordion-body">
                                                                    <div class="mini-grid">
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-ownership-<%= j %>-type">OwnershipType</label>
                                                                            <input id="ce-<%= i %>-ownership-<%= j %>-type" name="<%= ownershipPrefix %>.ownershipType" type="text" maxlength="20" value="<%= html(ownership != null ? ownership.getOwnershipType() : null) %>" list="general-ownership-type-options">
                                                                        </div>
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-ownership-<%= j %>-tin">TIN du detenteur</label>
                                                                            <input id="ce-<%= i %>-ownership-<%= j %>-tin" name="<%= ownershipPrefix %>.ownerTinDetail.value" type="text" maxlength="200" value="<%= html(tinValue(ownerTin)) %>">
                                                                        </div>
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-ownership-<%= j %>-issued-by">issuedBy</label>
                                                                            <input id="ce-<%= i %>-ownership-<%= j %>-issued-by" name="<%= ownershipPrefix %>.ownerTinDetail.issuedBy" type="text" maxlength="2" value="<%= html(tinIssuedBy(ownerTin)) %>" list="general-country-code-options">
                                                                        </div>
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-ownership-<%= j %>-tin-type">TypeOfTIN</label>
                                                                            <input id="ce-<%= i %>-ownership-<%= j %>-tin-type" name="<%= ownershipPrefix %>.ownerTinDetail.typeOfTin" type="text" maxlength="20" value="<%= html(tinType(ownerTin)) %>" list="general-tin-type-options">
                                                                        </div>
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-ownership-<%= j %>-percentage">OwnershipPercentage</label>
                                                                            <input id="ce-<%= i %>-ownership-<%= j %>-percentage" name="<%= ownershipPrefix %>.ownershipPercentage" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(ownership != null ? ownership.getOwnershipPercentage() : null)) %>">
                                                                            <span class="field-help">Saisir 50 pour 50 %. Le modele stocke 0,5.</span>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </details>
                                                        <% } } %>
                                                    </div>
                                                </details>

                                                <%
                                                    boolean hasIncompleteChange = false;
                                                    if (changes != null) {
                                                        for (OwnershipChange change : changes) {
                                                            if (change == null || !change.isComplete()) {
                                                                hasIncompleteChange = true;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                %>
                                                <details class="accordion accordion-nested" <%= detailsOpen(hasIncompleteChange) %>>
                                                    <summary class="accordion-summary">
                                                        <span>
                                                            <span class="accordion-title">Changements pendant l'exercice</span>
                                                            <span class="accordion-subtitle"><%= html(countLabel("changement", "changements", changes != null ? changes.size() : 0)) %></span>
                                                        </span>
                                                        <span class="accordion-meta"><%= (changes == null || changes.isEmpty()) ? optionalBadge(false) : validationBadge(validationResult, cePrefix + ".ownershipChanges", !hasIncompleteChange) %></span>
                                                    </summary>
                                                    <div class="accordion-actions">
                                                        <button class="button button-secondary" type="submit" name="action" value="add-ownership-change:<%= i %>">Ajouter un changement</button>
                                                    </div>
                                                    <div class="accordion-body">
                                                        <div class="inline-note">La situation apres changement correspond a l'identification et aux detentions courantes de la CE ; aucun bloc XML post ownership distinct n'est cree.</div>
                                                        <% if (changes == null || changes.isEmpty()) { %>
                                                            <div class="empty-state-inline">Aucun changement n'est encore renseigne pour cette CE.</div>
                                                        <% } else {
                                                            boolean openedIncompleteChange = false;
                                                            for (int j = 0; j < changes.size(); j++) {
                                                                OwnershipChange change = changes.get(j);
                                                                String changePrefix = cePrefix + ".ownershipChanges[" + j + "]";
                                                                List<PreOwnership> preOwnerships = change != null ? change.getPreOwnerships() : Collections.emptyList();
                                                                boolean changeComplete = change != null && change.isComplete();
                                                                boolean openChange = !changeComplete && !openedIncompleteChange;
                                                                openedIncompleteChange = openedIncompleteChange || openChange;
                                                        %>
                                                            <details class="accordion accordion-nested" <%= detailsOpen(openChange) %>>
                                                                <summary class="accordion-summary">
                                                                    <span>
                                                                        <span class="accordion-title">Changement <%= j + 1 %> &mdash; <%= html(dateValue(change != null ? change.getChangeDate() : null)) %></span>
                                                                        <span class="accordion-subtitle"><%= html(countLabel("PreOwnership", "PreOwnership", preOwnerships != null ? preOwnerships.size() : 0)) %></span>
                                                                    </span>
                                                                    <span class="accordion-meta"><%= validationBadge(validationResult, changePrefix, changeComplete) %></span>
                                                                </summary>
                                                                <div class="accordion-actions">
                                                                    <button class="button button-danger" type="submit" name="action" value="remove-ownership-change:<%= i %>:<%= j %>">Supprimer</button>
                                                                </div>
                                                                <div class="accordion-body">
                                                                    <div class="mini-grid">
                                                                        <div class="form-field">
                                                                            <label for="ce-<%= i %>-change-<%= j %>-date">ChangeDate</label>
                                                                            <input id="ce-<%= i %>-change-<%= j %>-date" name="<%= changePrefix %>.changeDate" type="date" value="<%= html(dateValue(change != null ? change.getChangeDate() : null)) %>">
                                                                        </div>
                                                                        <div class="form-field form-field-full">
                                                                            <label for="ce-<%= i %>-change-<%= j %>-pre-status">PreGlobeStatus</label>
                                                                            <input id="ce-<%= i %>-change-<%= j %>-pre-status" name="<%= changePrefix %>.preGlobeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(change != null ? change.getPreGlobeStatuses() : null)) %>" list="general-pre-globe-status-options">
                                                                            <span class="field-help">Codes GIR701 a GIR721 separes par des virgules.</span>
                                                                        </div>
                                                                    </div>
                                                                    <%
                                                                        boolean hasIncompletePreOwnership = false;
                                                                        if (preOwnerships != null) {
                                                                            for (PreOwnership preOwnership : preOwnerships) {
                                                                                if (preOwnership == null || !preOwnership.isComplete()) {
                                                                                    hasIncompletePreOwnership = true;
                                                                                    break;
                                                                                }
                                                                            }
                                                                        }
                                                                    %>
                                                                    <details class="accordion accordion-nested" <%= detailsOpen(hasIncompletePreOwnership) %>>
                                                                        <summary class="accordion-summary">
                                                                            <span>
                                                                                <span class="accordion-title">PreOwnership</span>
                                                                                <span class="accordion-subtitle"><%= html(countLabel("detention anterieure", "detentions anterieures", preOwnerships != null ? preOwnerships.size() : 0)) %></span>
                                                                            </span>
                                                                            <span class="accordion-meta"><%= (preOwnerships == null || preOwnerships.isEmpty()) ? optionalBadge(false) : validationBadge(validationResult, changePrefix + ".preOwnerships", !hasIncompletePreOwnership) %></span>
                                                                        </summary>
                                                                        <div class="accordion-actions">
                                                                            <button class="button button-secondary" type="submit" name="action" value="add-pre-ownership:<%= i %>:<%= j %>">Ajouter une detention anterieure</button>
                                                                        </div>
                                                                        <div class="accordion-body">
                                                                            <% if (preOwnerships == null || preOwnerships.isEmpty()) { %>
                                                                                <div class="empty-state-inline">Aucune detention anterieure n'est renseignee.</div>
                                                                            <% } else {
                                                                                boolean openedIncompletePreOwnership = false;
                                                                                for (int k = 0; k < preOwnerships.size(); k++) {
                                                                                    PreOwnership preOwnership = preOwnerships.get(k);
                                                                                    Tin preTin = preOwnership != null ? preOwnership.getTin() : null;
                                                                                    String prePrefix = changePrefix + ".preOwnerships[" + k + "]";
                                                                                    boolean preComplete = preOwnership != null && preOwnership.isComplete();
                                                                                    boolean openPre = !preComplete && !openedIncompletePreOwnership;
                                                                                    openedIncompletePreOwnership = openedIncompletePreOwnership || openPre;
                                                                                    String preType = preOwnership != null && preOwnership.getOwnershipType() != null ? preOwnership.getOwnershipType() : "type non renseigne";
                                                                            %>
                                                                                <details class="accordion accordion-nested" <%= detailsOpen(openPre) %>>
                                                                                    <summary class="accordion-summary">
                                                                                        <span>
                                                                                            <span class="accordion-title">PreOwnership <%= k + 1 %> &mdash; <%= html(preType) %> &mdash; <%= html(tinSummary(preTin)) %></span>
                                                                                            <span class="accordion-subtitle"><%= html(percentageDisplay(preOwnership != null ? preOwnership.getPreOwnershipPercentage() : null)) %>%</span>
                                                                                        </span>
                                                                                        <span class="accordion-meta"><%= validationBadge(validationResult, prePrefix, preComplete) %></span>
                                                                                    </summary>
                                                                                    <div class="accordion-actions">
                                                                                        <button class="button button-danger" type="submit" name="action" value="remove-pre-ownership:<%= i %>:<%= j %>:<%= k %>">Supprimer</button>
                                                                                    </div>
                                                                                    <div class="accordion-body">
                                                                                        <div class="mini-grid">
                                                                                            <div class="form-field">
                                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-type">OwnershipType</label>
                                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-type" name="<%= prePrefix %>.ownershipType" type="text" maxlength="20" value="<%= html(preOwnership != null ? preOwnership.getOwnershipType() : null) %>" list="general-ownership-type-options">
                                                                                            </div>
                                                                                            <div class="form-field">
                                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin">TIN</label>
                                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin" name="<%= prePrefix %>.tin.value" type="text" maxlength="200" value="<%= html(tinValue(preTin)) %>">
                                                                                            </div>
                                                                                            <div class="form-field">
                                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-issued-by">issuedBy</label>
                                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-issued-by" name="<%= prePrefix %>.tin.issuedBy" type="text" maxlength="2" value="<%= html(tinIssuedBy(preTin)) %>" list="general-country-code-options">
                                                                                            </div>
                                                                                            <div class="form-field">
                                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin-type">TypeOfTIN</label>
                                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin-type" name="<%= prePrefix %>.tin.typeOfTin" type="text" maxlength="20" value="<%= html(tinType(preTin)) %>" list="general-tin-type-options">
                                                                                            </div>
                                                                                            <div class="form-field">
                                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-percentage">PreOwnershipPercentage</label>
                                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-percentage" name="<%= prePrefix %>.preOwnershipPercentage" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(preOwnership != null ? preOwnership.getPreOwnershipPercentage() : null)) %>">
                                                                                            </div>
                                                                                        </div>
                                                                                    </div>
                                                                                </details>
                                                                            <% } } %>
                                                                        </div>
                                                                    </details>
                                                                </div>
                                                            </details>
                                                        <% } } %>
                                                    </div>
                                                </details>

                                                <%
                                                    boolean qiirHasValue = qiir != null && qiir.hasAnyValue();
                                                    boolean qiirComplete = qiir == null || qiir.isComplete();
                                                %>
                                                <details class="accordion accordion-nested" <%= detailsOpen(qiirHasValue && !qiirComplete) %>>
                                                    <summary class="accordion-summary">
                                                        <span>
                                                            <span class="accordion-title">QIIR</span>
                                                            <span class="accordion-subtitle"><%= html(qiir != null && qiir.getPopeIpe() != null ? qiir.getPopeIpe() : "Non renseigne") %></span>
                                                        </span>
                                                        <span class="accordion-meta"><%= qiirHasValue ? validationBadge(validationResult, cePrefix + ".qiir", qiirComplete) : optionalBadge(false) %></span>
                                                    </summary>
                                                    <div class="accordion-body">
                                                        <div class="inline-note">A completer uniquement pour une CE POPE, IPE ou Parent Entity Art10.3.5.</div>
                                                        <div class="mini-grid">
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qiir-pope-ipe">POPE-IPE</label>
                                                                <input id="ce-<%= i %>-qiir-pope-ipe" name="<%= cePrefix %>.qiir.popeIpe" type="text" maxlength="20" value="<%= html(qiir != null ? qiir.getPopeIpe() : null) %>" list="general-pope-ipe-options">
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qiir-exception-rule">ExceptionRule</label>
                                                                <%
                                                                    String exceptionRule = qiirException != null ? qiirException.getExceptionRule() : null;
                                                                %>
                                                                <select id="ce-<%= i %>-qiir-exception-rule" name="<%= cePrefix %>.qiir.exception.exceptionRule">
                                                                    <option value="" <%= exceptionRule == null ? "selected" : "" %>>Aucune exception</option>
                                                                    <option value="<%= QiirException.RULE_ART_2_1_3 %>" <%= selected(exceptionRule, QiirException.RULE_ART_2_1_3) %>>Art2.1.3</option>
                                                                    <option value="<%= QiirException.RULE_ART_2_1_5 %>" <%= selected(exceptionRule, QiirException.RULE_ART_2_1_5) %>>Art2.1.5</option>
                                                                </select>
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qiir-tin">TIN exception</label>
                                                                <input id="ce-<%= i %>-qiir-tin" name="<%= cePrefix %>.qiir.exception.tin.value" type="text" maxlength="200" value="<%= html(tinValue(qiirTin)) %>">
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qiir-issued-by">TIN issuedBy</label>
                                                                <input id="ce-<%= i %>-qiir-issued-by" name="<%= cePrefix %>.qiir.exception.tin.issuedBy" type="text" maxlength="2" value="<%= html(tinIssuedBy(qiirTin)) %>" list="general-country-code-options">
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qiir-tin-type">TypeOfTIN</label>
                                                                <input id="ce-<%= i %>-qiir-tin-type" name="<%= cePrefix %>.qiir.exception.tin.typeOfTin" type="text" maxlength="20" value="<%= html(tinType(qiirTin)) %>" list="general-tin-type-options">
                                                            </div>
                                                        </div>
                                                    </div>
                                                </details>

                                                <%
                                                    boolean qutprHasValue = qutpr != null && qutpr.hasAnyValue();
                                                    boolean qutprComplete = qutpr == null || qutpr.isComplete();
                                                    Boolean qutprArt93 = qutpr != null ? qutpr.getArt93() : null;
                                                    Boolean upeOwnership = qutpr != null ? qutpr.getUpeOwnership() : null;
                                                %>
                                                <details class="accordion accordion-nested" <%= detailsOpen(qutprHasValue && !qutprComplete) %>>
                                                    <summary class="accordion-summary">
                                                        <span>
                                                            <span class="accordion-title">QUTPR</span>
                                                            <span class="accordion-subtitle">Art9.3 : <%= html(displayValue(qutprArt93)) %></span>
                                                        </span>
                                                        <span class="accordion-meta"><%= qutprHasValue ? validationBadge(validationResult, cePrefix + ".qutpr", qutprComplete) : optionalBadge(false) %></span>
                                                    </summary>
                                                    <div class="accordion-body">
                                                        <% if (Boolean.TRUE.equals(qutprArt93)) { %>
                                                            <div class="inline-note">Art9.3 est a oui : AggOwnership et UPEOwnership ne sont normalement pas completes.</div>
                                                        <% } %>
                                                        <div class="mini-grid">
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qutpr-art93">Art9.3</label>
                                                                <select id="ce-<%= i %>-qutpr-art93" name="<%= cePrefix %>.qutpr.art93">
                                                                    <option value="" <%= qutprArt93 == null ? "selected" : "" %>>Non renseigne</option>
                                                                    <option value="true" <%= selected(qutprArt93, true) %>>Oui</option>
                                                                    <option value="false" <%= selected(qutprArt93, false) %>>Non</option>
                                                                </select>
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qutpr-agg">AggOwnership</label>
                                                                <input id="ce-<%= i %>-qutpr-agg" name="<%= cePrefix %>.qutpr.aggregateOwnership" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(qutpr != null ? qutpr.getAggregateOwnership() : null)) %>">
                                                            </div>
                                                            <div class="form-field">
                                                                <label for="ce-<%= i %>-qutpr-upe">UPEOwnership</label>
                                                                <select id="ce-<%= i %>-qutpr-upe" name="<%= cePrefix %>.qutpr.upeOwnership">
                                                                    <option value="" <%= upeOwnership == null ? "selected" : "" %>>Non renseigne</option>
                                                                    <option value="true" <%= selected(upeOwnership, true) %>>Oui</option>
                                                                    <option value="false" <%= selected(upeOwnership, false) %>>Non</option>
                                                                </select>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </details>
                                            </div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>

                            <details class="accordion" <%= detailsOpen(excludedEntities == null || excludedEntities.isEmpty() || hasIncompleteExcludedEntity) %>>
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Entites exclues</span>
                                        <span class="accordion-subtitle"><%= html(countLabel("entite", "entites", excludedEntities != null ? excludedEntities.size() : 0)) %></span>
                                    </span>
                                    <span class="accordion-meta"><%= (excludedEntities == null || excludedEntities.isEmpty()) ? optionalBadge(false) : validationBadge(validationResult, "generalSection.excludedEntities", excludedListComplete) %></span>
                                </summary>
                                <div class="accordion-actions">
                                    <button class="button button-secondary" type="submit" name="action" value="add-excluded-entity">Ajouter une entite exclue</button>
                                </div>
                                <div class="accordion-body">
                                    <% if (excludedEntities == null || excludedEntities.isEmpty()) { %>
                                        <div class="empty-state-inline">Aucune entite exclue n'est encore creee.</div>
                                    <% } else {
                                        boolean openedIncompleteExcludedEntity = false;
                                        for (int i = 0; i < excludedEntities.size(); i++) {
                                            ExcludedEntity excludedEntity = excludedEntities.get(i);
                                            String excludedPrefix = "generalSection.excludedEntities[" + i + "]";
                                            boolean excludedComplete = excludedEntity != null && excludedEntity.isComplete();
                                            boolean openExcluded = !excludedComplete && !openedIncompleteExcludedEntity;
                                            openedIncompleteExcludedEntity = openedIncompleteExcludedEntity || openExcluded;
                                    %>
                                        <details class="accordion entity-accordion accordion-nested" <%= detailsOpen(openExcluded) %>>
                                            <summary class="accordion-summary">
                                                <span>
                                                    <span class="accordion-title">Entite exclue <%= i + 1 %> &mdash; <%= html(displayValue(excludedEntity != null ? excludedEntity.getName() : null)) %></span>
                                                    <span class="accordion-subtitle"><%= html(displayValue(excludedEntity != null ? excludedEntity.getType() : null)) %></span>
                                                </span>
                                                <span class="accordion-meta"><%= validationBadge(validationResult, excludedPrefix, excludedComplete) %></span>
                                            </summary>
                                            <div class="accordion-actions">
                                                <button class="button button-danger" type="submit" name="action" value="remove-excluded-entity:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="accordion-body">
                                                <div class="mini-grid">
                                                    <div class="form-field">
                                                        <label for="excluded-<%= i %>-name">Name</label>
                                                        <input id="excluded-<%= i %>-name" name="<%= excludedPrefix %>.name" type="text" maxlength="200" value="<%= html(excludedEntity != null ? excludedEntity.getName() : null) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="excluded-<%= i %>-type">Type</label>
                                                        <input id="excluded-<%= i %>-type" name="<%= excludedPrefix %>.type" type="text" maxlength="20" value="<%= html(excludedEntity != null ? excludedEntity.getType() : null) %>" list="general-excluded-entity-options">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="excluded-<%= i %>-change">Change</label>
                                                        <%
                                                            Boolean excludedChange = excludedEntity != null ? excludedEntity.getChangedSincePreviousYear() : null;
                                                        %>
                                                        <select id="excluded-<%= i %>-change" name="<%= excludedPrefix %>.changedSincePreviousYear">
                                                            <option value="" <%= excludedChange == null ? "selected" : "" %>>Non renseigne</option>
                                                            <option value="true" <%= selected(excludedChange, true) %>>Oui</option>
                                                            <option value="false" <%= selected(excludedChange, false) %>>Non</option>
                                                        </select>
                                                    </div>
                                                </div>
                                            </div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>

                            <details class="accordion">
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Changements non reportes</span>
                                        <span class="accordion-subtitle">Indicateur UnreportChangeCorpStr</span>
                                    </span>
                                    <span class="accordion-meta"><%= generalSection != null && generalSection.getUnreportedChangesInCorporateStructure() != null ? completionBadge(true) : optionalBadge(false) %></span>
                                </summary>
                                <div class="accordion-body">
                                    <div class="form-field">
                                        <label for="general-unreported-changes">UnreportChangeCorpStr</label>
                                        <select id="general-unreported-changes" name="generalSection.unreportedChangesInCorporateStructure">
                                            <option value="" <%= generalSection == null || generalSection.getUnreportedChangesInCorporateStructure() == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                            <option value="true" <%= generalSection != null && Boolean.TRUE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Oui</option>
                                            <option value="false" <%= generalSection != null && Boolean.FALSE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Non</option>
                                        </select>
                                    </div>
                                </div>
                            </details>

                            <details class="accordion">
                                <summary class="accordion-summary">
                                    <span>
                                        <span class="accordion-title">Informations additionnelles</span>
                                        <span class="accordion-subtitle">AdditionalInfo et futur composant AdditionalDataPoint</span>
                                    </span>
                                    <span class="accordion-meta"><%= generalSection != null && generalSection.getAdditionalInfo() != null ? completionBadge(true) : optionalBadge(false) %></span>
                                </summary>
                                <div class="accordion-body">
                                    <div class="form-field">
                                        <label for="general-additional-info">AdditionalInfo</label>
                                        <textarea id="general-additional-info" name="generalSection.additionalInfo"><%= html(generalSection != null ? generalSection.getAdditionalInfo() : null) %></textarea>
                                    </div>
                                    <div class="inline-note">TODO : brancher un composant AdditionalDataPoint dedie. Le modele Java existe deja, mais aucun composant reutilisable n'est encore present dans cette JSP.</div>
                                </div>
                            </details>
                        </div>

                        <div class="form-actions">
                            <button class="button button-primary" type="submit" name="action" value="save-step">Enregistrer ce bloc</button>
                        </div>
                    </form>
                    <%-- Ancien affichage GeneralSection remplace par les accordions ci-dessus.
                    <div class="field-grid">
                        <div class="field-item"><strong>Entite mere ultime</strong><span>Identification de l'UPE et statuts GloBE applicables.</span></div>
                        <div class="field-item"><strong>Entites constitutives</strong><span>Liste des entites du groupe et leurs liens de detention.</span></div>
                        <div class="field-item"><strong>Entites exclues</strong><span>Entites hors perimetre et motifs d'exclusion.</span></div>
                        <div class="field-item"><strong>Changements de structure</strong><span>Evenements de detention ou de structure depuis l'exercice precedent.</span></div>
                    </div>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <h3>Informations generales / Perimetre du groupe</h3>
                        <datalist id="general-country-code-options">
                            <% for (ReferenceOption option : commonCountryCodes) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-rules-options">
                            <% for (ReferenceOption option : rulesOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-globe-status-options">
                            <% for (ReferenceOption option : globeStatusOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <datalist id="general-pre-globe-status-options">
                            <% for (ReferenceOption option : preGlobeStatusOptions) { %>
                                <option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option>
                            <% } %>
                        </datalist>
                        <div class="form-grid">
                            <div class="form-section-title">References documentaires GeneralSection</div>
                            <div class="form-field">
                                <label for="general-doc-type-indic">DocTypeIndic <span class="required-marker">*</span></label>
                                <%
                                    String generalDocTypeIndic = generalDocSpec != null ? generalDocSpec.getDocTypeIndic() : null;
                                %>
                                <select id="general-doc-type-indic" name="generalSection.docSpec.docTypeIndic">
                                    <option value="" <%= generalDocTypeIndic == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <% if (generalDocTypeIndic != null && !containsOption(docTypeIndicOptions, generalDocTypeIndic)) { %>
                                        <option value="<%= html(generalDocTypeIndic) %>" selected><%= html(generalDocTypeIndic) %> - Valeur actuelle</option>
                                    <% } %>
                                    <% for (ReferenceOption option : docTypeIndicOptions) { %>
                                        <option value="<%= html(option.getCode()) %>" <%= selected(generalDocTypeIndic, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="form-field">
                                <label for="general-doc-ref-id">DocRefId <span class="required-marker">*</span></label>
                                <input id="general-doc-ref-id" name="generalSection.docSpec.docRefId" type="text" maxlength="200" value="<%= html(generalDocSpec != null ? generalDocSpec.getDocRefId() : null) %>">
                            </div>
                            <div class="form-field form-field-full">
                                <label for="general-corr-doc-ref-id">CorrDocRefId</label>
                                <input id="general-corr-doc-ref-id" name="generalSection.docSpec.corrDocRefId" type="text" maxlength="200" value="<%= html(generalDocSpec != null ? generalDocSpec.getCorrDocRefId() : null) %>">
                            </div>

                            <div class="repeater-section">
                                <div class="repeater-header">
                                    <h4>Juridictions destinataires du tableau Informations generales / Perimetre du groupe</h4>
                                </div>
                                <% if (generalRecipients == null || generalRecipients.isEmpty()) { %>
                                    <div class="empty-state-inline">Aucune juridiction destinataire n'est encore renseignee.</div>
                                <% } else { %>
                                    <div class="chip-row">
                                        <% for (String recipient : generalRecipients) { %>
                                            <span class="chip"><%= html(recipient) %></span>
                                        <% } %>
                                    </div>
                                <% } %>
                                <div class="form-field">
                                    <label for="general-recipient-jurisdictions">RecJurCode <span class="required-marker">*</span></label>
                                    <input id="general-recipient-jurisdictions" name="generalSection.recipientJurisdictionCodes" type="text" maxlength="200" value="<%= html(commaSeparated(generalRecipients)) %>" list="general-country-code-options">
                                    <span class="field-help">Plusieurs juridictions peuvent etre saisies avec des virgules, par exemple FR,DE,IT.</span>
                                </div>
                            </div>

                            <div class="repeater-section">
                                <div class="repeater-header">
                                    <h4>Entites meres ultimes</h4>
                                    <button class="button button-secondary" type="submit" name="action" value="add-upe">Ajouter une UPE</button>
                                </div>
                                <% if (upes == null || upes.isEmpty()) { %>
                                    <div class="empty-state-inline">Aucune UPE n'est encore creee.</div>
                                <% } else { %>
                                    <% for (int i = 0; i < upes.size(); i++) {
                                        Upe upe = upes.get(i);
                                        EntityIdentification upeId = upe != null ? upe.getIdentification() : null;
                                        Tin upeTin = primaryTin(upeId);
                                        String upePrefix = "generalSection.ultimateParentEntities[" + i + "]";
                                    %>
                                        <div class="entity-card">
                                            <div class="repeater-header">
                                                <h4>UPE <%= i + 1 %></h4>
                                                <button class="button button-danger" type="submit" name="action" value="remove-upe:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="mini-grid">
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-choice">Type UPE</label>
                                                    <select id="upe-<%= i %>-choice" name="<%= upePrefix %>.excludedEntity">
                                                        <option value="" <%= upe == null || upe.getExcludedEntity() == null ? "selected" : "" %>>Non renseigne</option>
                                                        <option value="false" <%= selected(upe != null ? upe.getExcludedEntity() : null, false) %>>OtherUPE</option>
                                                        <option value="true" <%= selected(upe != null ? upe.getExcludedEntity() : null, true) %>>ExcludedUPE</option>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-excluded-status">ExcludedUPEStatus</label>
                                                    <%
                                                        String excludedUpeStatus = upe != null ? upe.getExcludedUpeStatus() : null;
                                                    %>
                                                    <select id="upe-<%= i %>-excluded-status" name="<%= upePrefix %>.excludedUpeStatus">
                                                        <option value="" <%= excludedUpeStatus == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (excludedUpeStatus != null && !containsOption(excludedUpeStatusOptions, excludedUpeStatus)) { %>
                                                            <option value="<%= html(excludedUpeStatus) %>" selected><%= html(excludedUpeStatus) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : excludedUpeStatusOptions) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(excludedUpeStatus, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-art1035">Art10.3.5</label>
                                                    <%
                                                        String upeArt1035 = upe != null ? upe.getArticle1035JurisdictionCode() : null;
                                                    %>
                                                    <select id="upe-<%= i %>-art1035" name="<%= upePrefix %>.article1035JurisdictionCode">
                                                        <option value="" <%= upeArt1035 == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (upeArt1035 != null && !containsOption(commonCountryCodes, upeArt1035)) { %>
                                                            <option value="<%= html(upeArt1035) %>" selected><%= html(upeArt1035) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : commonCountryCodes) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(upeArt1035, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-name">Name <span class="required-marker">*</span></label>
                                                    <input id="upe-<%= i %>-name" name="<%= upePrefix %>.identification.name" type="text" maxlength="200" value="<%= html(upeId != null ? upeId.getName() : null) %>">
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-residence">ResCountryCode</label>
                                                    <input id="upe-<%= i %>-residence" name="<%= upePrefix %>.identification.residenceCountryCodes" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getResidenceCountryCodes() : null)) %>" list="general-country-code-options">
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-tin">TIN <span class="required-marker">*</span></label>
                                                    <input id="upe-<%= i %>-tin" name="<%= upePrefix %>.identification.tins[0].value" type="text" maxlength="200" value="<%= html(tinValue(upeTin)) %>">
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-tin-issued-by">TIN issuedBy</label>
                                                    <select id="upe-<%= i %>-tin-issued-by" name="<%= upePrefix %>.identification.tins[0].issuedBy">
                                                        <option value="" <%= tinIssuedBy(upeTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (tinIssuedBy(upeTin) != null && !containsOption(commonCountryCodes, tinIssuedBy(upeTin))) { %>
                                                            <option value="<%= html(tinIssuedBy(upeTin)) %>" selected><%= html(tinIssuedBy(upeTin)) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : commonCountryCodes) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinIssuedBy(upeTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-tin-type">TypeOfTIN</label>
                                                    <select id="upe-<%= i %>-tin-type" name="<%= upePrefix %>.identification.tins[0].typeOfTin">
                                                        <option value="" <%= tinType(upeTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (tinType(upeTin) != null && !containsOption(tinTypeOptions, tinType(upeTin))) { %>
                                                            <option value="<%= html(tinType(upeTin)) %>" selected><%= html(tinType(upeTin)) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : tinTypeOptions) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinType(upeTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-rules">Rules</label>
                                                    <input id="upe-<%= i %>-rules" name="<%= upePrefix %>.identification.rules" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getRules() : null)) %>" list="general-rules-options">
                                                    <span class="field-help">Codes separes par des virgules.</span>
                                                </div>
                                                <div class="form-field">
                                                    <label for="upe-<%= i %>-globe-status">GlobeStatus</label>
                                                    <input id="upe-<%= i %>-globe-status" name="<%= upePrefix %>.identification.globeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(upeId != null ? upeId.getGlobeStatuses() : null)) %>" list="general-globe-status-options">
                                                </div>
                                            </div>
                                        </div>
                                    <% } %>
                                <% } %>
                            </div>

                            <div class="repeater-section">
                                <div class="repeater-header">
                                    <h4>Entites constitutives et membres de JV Group</h4>
                                    <button class="button button-secondary" type="submit" name="action" value="add-ce">Ajouter une CE</button>
                                </div>
                                <% if (constituentEntities == null || constituentEntities.isEmpty()) { %>
                                    <div class="empty-state-inline">Aucune entite constitutive n'est encore creee.</div>
                                <% } else { %>
                                    <% for (int i = 0; i < constituentEntities.size(); i++) {
                                        ConstituentEntity ce = constituentEntities.get(i);
                                        EntityIdentification ceId = ce != null ? ce.getIdentification() : null;
                                        Tin ceTin = primaryTin(ceId);
                                        String cePrefix = "generalSection.constituentEntities[" + i + "]";
                                        List<Ownership> ownerships = ce != null ? ce.getOwnerships() : Collections.emptyList();
                                        List<OwnershipChange> changes = ce != null ? ce.getOwnershipChanges() : Collections.emptyList();
                                        Qiir qiir = ce != null ? ce.getQiir() : null;
                                        QiirException qiirException = qiir != null ? qiir.getException() : null;
                                        Tin qiirTin = qiirException != null ? qiirException.getTin() : null;
                                        Qutpr qutpr = ce != null ? ce.getQutpr() : null;
                                    %>
                                        <div class="entity-card">
                                            <div class="repeater-header">
                                                <h4>CE <%= i + 1 %></h4>
                                                <button class="button button-danger" type="submit" name="action" value="remove-ce:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="mini-grid">
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-name">Name <span class="required-marker">*</span></label>
                                                    <input id="ce-<%= i %>-name" name="<%= cePrefix %>.identification.name" type="text" maxlength="200" value="<%= html(ceId != null ? ceId.getName() : null) %>">
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-residence">ResCountryCode</label>
                                                    <input id="ce-<%= i %>-residence" name="<%= cePrefix %>.identification.residenceCountryCodes" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getResidenceCountryCodes() : null)) %>" list="general-country-code-options">
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-tin">TIN <span class="required-marker">*</span></label>
                                                    <input id="ce-<%= i %>-tin" name="<%= cePrefix %>.identification.tins[0].value" type="text" maxlength="200" value="<%= html(tinValue(ceTin)) %>">
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-tin-issued-by">TIN issuedBy</label>
                                                    <select id="ce-<%= i %>-tin-issued-by" name="<%= cePrefix %>.identification.tins[0].issuedBy">
                                                        <option value="" <%= tinIssuedBy(ceTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (tinIssuedBy(ceTin) != null && !containsOption(commonCountryCodes, tinIssuedBy(ceTin))) { %>
                                                            <option value="<%= html(tinIssuedBy(ceTin)) %>" selected><%= html(tinIssuedBy(ceTin)) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : commonCountryCodes) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinIssuedBy(ceTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-tin-type">TypeOfTIN</label>
                                                    <select id="ce-<%= i %>-tin-type" name="<%= cePrefix %>.identification.tins[0].typeOfTin">
                                                        <option value="" <%= tinType(ceTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (tinType(ceTin) != null && !containsOption(tinTypeOptions, tinType(ceTin))) { %>
                                                            <option value="<%= html(tinType(ceTin)) %>" selected><%= html(tinType(ceTin)) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : tinTypeOptions) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinType(ceTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-rules">Rules</label>
                                                    <input id="ce-<%= i %>-rules" name="<%= cePrefix %>.identification.rules" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getRules() : null)) %>" list="general-rules-options">
                                                </div>
                                                <div class="form-field">
                                                    <label for="ce-<%= i %>-globe-status">GlobeStatus</label>
                                                    <input id="ce-<%= i %>-globe-status" name="<%= cePrefix %>.identification.globeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(ceId != null ? ceId.getGlobeStatuses() : null)) %>" list="general-globe-status-options">
                                                </div>
                                            </div>

                                            <div class="nested-card">
                                                <div class="repeater-header">
                                                    <h5>Detentions</h5>
                                                    <button class="button button-secondary" type="submit" name="action" value="add-ownership:<%= i %>">Ajouter une detention</button>
                                                </div>
                                                <% if (ownerships == null || ownerships.isEmpty()) { %>
                                                    <div class="empty-state-inline">Aucune detention n'est encore renseignee pour cette CE.</div>
                                                <% } else { %>
                                                    <% for (int j = 0; j < ownerships.size(); j++) {
                                                        Ownership ownership = ownerships.get(j);
                                                        Tin ownerTin = ownership != null ? ownership.getOwnerTinDetail() : null;
                                                        String ownershipPrefix = cePrefix + ".ownerships[" + j + "]";
                                                        String ownershipType = ownership != null ? ownership.getOwnershipType() : null;
                                                    %>
                                                        <div class="nested-card">
                                                            <div class="repeater-header">
                                                                <h5>Detention <%= j + 1 %></h5>
                                                                <button class="button button-danger" type="submit" name="action" value="remove-ownership:<%= i %>:<%= j %>">Supprimer</button>
                                                            </div>
                                                            <div class="mini-grid">
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-ownership-<%= j %>-type">OwnershipType</label>
                                                                    <select id="ce-<%= i %>-ownership-<%= j %>-type" name="<%= ownershipPrefix %>.ownershipType">
                                                                        <option value="" <%= ownershipType == null ? "selected" : "" %>>Non renseigne</option>
                                                                        <% if (ownershipType != null && !containsOption(ownershipTypeOptions, ownershipType)) { %>
                                                                            <option value="<%= html(ownershipType) %>" selected><%= html(ownershipType) %> - Valeur actuelle</option>
                                                                        <% } %>
                                                                        <% for (ReferenceOption option : ownershipTypeOptions) { %>
                                                                            <option value="<%= html(option.getCode()) %>" <%= selected(ownershipType, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                        <% } %>
                                                                    </select>
                                                                </div>
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-ownership-<%= j %>-tin">TIN du detenteur</label>
                                                                    <input id="ce-<%= i %>-ownership-<%= j %>-tin" name="<%= ownershipPrefix %>.ownerTinDetail.value" type="text" maxlength="200" value="<%= html(tinValue(ownerTin)) %>">
                                                                </div>
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-ownership-<%= j %>-issued-by">issuedBy</label>
                                                                    <select id="ce-<%= i %>-ownership-<%= j %>-issued-by" name="<%= ownershipPrefix %>.ownerTinDetail.issuedBy">
                                                                        <option value="" <%= tinIssuedBy(ownerTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                                        <% for (ReferenceOption option : commonCountryCodes) { %>
                                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinIssuedBy(ownerTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                        <% } %>
                                                                    </select>
                                                                </div>
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-ownership-<%= j %>-tin-type">TypeOfTIN</label>
                                                                    <select id="ce-<%= i %>-ownership-<%= j %>-tin-type" name="<%= ownershipPrefix %>.ownerTinDetail.typeOfTin">
                                                                        <option value="" <%= tinType(ownerTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                                        <% for (ReferenceOption option : tinTypeOptions) { %>
                                                                            <option value="<%= html(option.getCode()) %>" <%= selected(tinType(ownerTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                        <% } %>
                                                                    </select>
                                                                </div>
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-ownership-<%= j %>-percentage">OwnershipPercentage</label>
                                                                    <input id="ce-<%= i %>-ownership-<%= j %>-percentage" name="<%= ownershipPrefix %>.ownershipPercentage" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(ownership != null ? ownership.getOwnershipPercentage() : null)) %>">
                                                                    <span class="field-help">Saisir 50 pour 50 %. Le modele stocke 0,5.</span>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    <% } %>
                                                <% } %>
                                            </div>

                                            <div class="nested-card">
                                                <div class="repeater-header">
                                                    <h5>Changements pendant l'exercice</h5>
                                                    <button class="button button-secondary" type="submit" name="action" value="add-ownership-change:<%= i %>">Ajouter un changement</button>
                                                </div>
                                                <div class="inline-note">La situation apres changement correspond a l'identification et aux detentions courantes de la CE ; aucun bloc XML post ownership distinct n'est cree.</div>
                                                <% if (changes == null || changes.isEmpty()) { %>
                                                    <div class="empty-state-inline">Aucun changement n'est encore renseigne pour cette CE.</div>
                                                <% } else { %>
                                                    <% for (int j = 0; j < changes.size(); j++) {
                                                        OwnershipChange change = changes.get(j);
                                                        String changePrefix = cePrefix + ".ownershipChanges[" + j + "]";
                                                        List<PreOwnership> preOwnerships = change != null ? change.getPreOwnerships() : Collections.emptyList();
                                                    %>
                                                        <div class="nested-card">
                                                            <div class="repeater-header">
                                                                <h5>Changement <%= j + 1 %></h5>
                                                                <button class="button button-danger" type="submit" name="action" value="remove-ownership-change:<%= i %>:<%= j %>">Supprimer</button>
                                                            </div>
                                                            <div class="mini-grid">
                                                                <div class="form-field">
                                                                    <label for="ce-<%= i %>-change-<%= j %>-date">ChangeDate</label>
                                                                    <input id="ce-<%= i %>-change-<%= j %>-date" name="<%= changePrefix %>.changeDate" type="date" value="<%= html(dateValue(change != null ? change.getChangeDate() : null)) %>">
                                                                </div>
                                                                <div class="form-field form-field-full">
                                                                    <label for="ce-<%= i %>-change-<%= j %>-pre-status">PreGlobeStatus</label>
                                                                    <input id="ce-<%= i %>-change-<%= j %>-pre-status" name="<%= changePrefix %>.preGlobeStatuses" type="text" maxlength="200" value="<%= html(commaSeparated(change != null ? change.getPreGlobeStatuses() : null)) %>" list="general-pre-globe-status-options">
                                                                    <span class="field-help">Codes GIR701 a GIR721 separes par des virgules.</span>
                                                                </div>
                                                            </div>
                                                            <div class="repeater-header">
                                                                <h5>PreOwnership</h5>
                                                                <button class="button button-secondary" type="submit" name="action" value="add-pre-ownership:<%= i %>:<%= j %>">Ajouter une detention anterieure</button>
                                                            </div>
                                                            <% if (preOwnerships == null || preOwnerships.isEmpty()) { %>
                                                                <div class="empty-state-inline">Aucune detention anterieure n'est renseignee.</div>
                                                            <% } else { %>
                                                                <% for (int k = 0; k < preOwnerships.size(); k++) {
                                                                    PreOwnership preOwnership = preOwnerships.get(k);
                                                                    Tin preTin = preOwnership != null ? preOwnership.getTin() : null;
                                                                    String prePrefix = changePrefix + ".preOwnerships[" + k + "]";
                                                                    String preType = preOwnership != null ? preOwnership.getOwnershipType() : null;
                                                                %>
                                                                    <div class="nested-card">
                                                                        <div class="repeater-header">
                                                                            <h5>PreOwnership <%= k + 1 %></h5>
                                                                            <button class="button button-danger" type="submit" name="action" value="remove-pre-ownership:<%= i %>:<%= j %>:<%= k %>">Supprimer</button>
                                                                        </div>
                                                                        <div class="mini-grid">
                                                                            <div class="form-field">
                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-type">OwnershipType</label>
                                                                                <select id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-type" name="<%= prePrefix %>.ownershipType">
                                                                                    <option value="" <%= preType == null ? "selected" : "" %>>Non renseigne</option>
                                                                                    <% for (ReferenceOption option : ownershipTypeOptions) { %>
                                                                                        <option value="<%= html(option.getCode()) %>" <%= selected(preType, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                                    <% } %>
                                                                                </select>
                                                                            </div>
                                                                            <div class="form-field">
                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin">TIN</label>
                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin" name="<%= prePrefix %>.tin.value" type="text" maxlength="200" value="<%= html(tinValue(preTin)) %>">
                                                                            </div>
                                                                            <div class="form-field">
                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-issued-by">issuedBy</label>
                                                                                <select id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-issued-by" name="<%= prePrefix %>.tin.issuedBy">
                                                                                    <option value="" <%= tinIssuedBy(preTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                                                    <% for (ReferenceOption option : commonCountryCodes) { %>
                                                                                        <option value="<%= html(option.getCode()) %>" <%= selected(tinIssuedBy(preTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                                    <% } %>
                                                                                </select>
                                                                            </div>
                                                                            <div class="form-field">
                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin-type">TypeOfTIN</label>
                                                                                <select id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-tin-type" name="<%= prePrefix %>.tin.typeOfTin">
                                                                                    <option value="" <%= tinType(preTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                                                    <% for (ReferenceOption option : tinTypeOptions) { %>
                                                                                        <option value="<%= html(option.getCode()) %>" <%= selected(tinType(preTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                                                    <% } %>
                                                                                </select>
                                                                            </div>
                                                                            <div class="form-field">
                                                                                <label for="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-percentage">PreOwnershipPercentage</label>
                                                                                <input id="ce-<%= i %>-change-<%= j %>-pre-<%= k %>-percentage" name="<%= prePrefix %>.preOwnershipPercentage" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(preOwnership != null ? preOwnership.getPreOwnershipPercentage() : null)) %>">
                                                                            </div>
                                                                        </div>
                                                                    </div>
                                                                <% } %>
                                                            <% } %>
                                                        </div>
                                                    <% } %>
                                                <% } %>
                                            </div>

                                            <div class="nested-card">
                                                <h5>QIIR</h5>
                                                <div class="inline-note">A completer uniquement pour une CE POPE, IPE ou Parent Entity Art10.3.5.</div>
                                                <div class="mini-grid">
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qiir-pope-ipe">POPE-IPE</label>
                                                        <%
                                                            String popeIpe = qiir != null ? qiir.getPopeIpe() : null;
                                                        %>
                                                        <select id="ce-<%= i %>-qiir-pope-ipe" name="<%= cePrefix %>.qiir.popeIpe">
                                                            <option value="" <%= popeIpe == null ? "selected" : "" %>>Non renseigne</option>
                                                            <% for (ReferenceOption option : popeIpeOptions) { %>
                                                                <option value="<%= html(option.getCode()) %>" <%= selected(popeIpe, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                            <% } %>
                                                        </select>
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qiir-exception-rule">ExceptionRule</label>
                                                        <%
                                                            String exceptionRule = qiirException != null ? qiirException.getExceptionRule() : null;
                                                        %>
                                                        <select id="ce-<%= i %>-qiir-exception-rule" name="<%= cePrefix %>.qiir.exception.exceptionRule">
                                                            <option value="" <%= exceptionRule == null ? "selected" : "" %>>Aucune exception</option>
                                                            <option value="<%= QiirException.RULE_ART_2_1_3 %>" <%= selected(exceptionRule, QiirException.RULE_ART_2_1_3) %>>Art2.1.3</option>
                                                            <option value="<%= QiirException.RULE_ART_2_1_5 %>" <%= selected(exceptionRule, QiirException.RULE_ART_2_1_5) %>>Art2.1.5</option>
                                                        </select>
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qiir-tin">TIN exception</label>
                                                        <input id="ce-<%= i %>-qiir-tin" name="<%= cePrefix %>.qiir.exception.tin.value" type="text" maxlength="200" value="<%= html(tinValue(qiirTin)) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qiir-issued-by">TIN issuedBy</label>
                                                        <select id="ce-<%= i %>-qiir-issued-by" name="<%= cePrefix %>.qiir.exception.tin.issuedBy">
                                                            <option value="" <%= tinIssuedBy(qiirTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                            <% for (ReferenceOption option : commonCountryCodes) { %>
                                                                <option value="<%= html(option.getCode()) %>" <%= selected(tinIssuedBy(qiirTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                            <% } %>
                                                        </select>
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qiir-tin-type">TypeOfTIN</label>
                                                        <select id="ce-<%= i %>-qiir-tin-type" name="<%= cePrefix %>.qiir.exception.tin.typeOfTin">
                                                            <option value="" <%= tinType(qiirTin) == null ? "selected" : "" %>>Non renseigne</option>
                                                            <% for (ReferenceOption option : tinTypeOptions) { %>
                                                                <option value="<%= html(option.getCode()) %>" <%= selected(tinType(qiirTin), option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                            <% } %>
                                                        </select>
                                                    </div>
                                                </div>
                                            </div>

                                            <div class="nested-card">
                                                <h5>QUTPR</h5>
                                                <% Boolean qutprArt93 = qutpr != null ? qutpr.getArt93() : null; %>
                                                <% if (Boolean.TRUE.equals(qutprArt93)) { %>
                                                    <div class="inline-note">Art9.3 est a oui : AggOwnership et UPEOwnership ne sont normalement pas completes.</div>
                                                <% } %>
                                                <div class="mini-grid">
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qutpr-art93">Art9.3</label>
                                                        <select id="ce-<%= i %>-qutpr-art93" name="<%= cePrefix %>.qutpr.art93">
                                                            <option value="" <%= qutprArt93 == null ? "selected" : "" %>>Non renseigne</option>
                                                            <option value="true" <%= selected(qutprArt93, true) %>>Oui</option>
                                                            <option value="false" <%= selected(qutprArt93, false) %>>Non</option>
                                                        </select>
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qutpr-agg">AggOwnership</label>
                                                        <input id="ce-<%= i %>-qutpr-agg" name="<%= cePrefix %>.qutpr.aggregateOwnership" type="number" min="0" max="100" step="0.0001" value="<%= html(percentageDisplay(qutpr != null ? qutpr.getAggregateOwnership() : null)) %>">
                                                    </div>
                                                    <div class="form-field">
                                                        <label for="ce-<%= i %>-qutpr-upe">UPEOwnership</label>
                                                        <%
                                                            Boolean upeOwnership = qutpr != null ? qutpr.getUpeOwnership() : null;
                                                        %>
                                                        <select id="ce-<%= i %>-qutpr-upe" name="<%= cePrefix %>.qutpr.upeOwnership">
                                                            <option value="" <%= upeOwnership == null ? "selected" : "" %>>Non renseigne</option>
                                                            <option value="true" <%= selected(upeOwnership, true) %>>Oui</option>
                                                            <option value="false" <%= selected(upeOwnership, false) %>>Non</option>
                                                        </select>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    <% } %>
                                <% } %>
                            </div>

                            <div class="repeater-section">
                                <div class="repeater-header">
                                    <h4>Entites exclues</h4>
                                    <button class="button button-secondary" type="submit" name="action" value="add-excluded-entity">Ajouter une entite exclue</button>
                                </div>
                                <% if (excludedEntities == null || excludedEntities.isEmpty()) { %>
                                    <div class="empty-state-inline">Aucune entite exclue n'est encore creee.</div>
                                <% } else { %>
                                    <% for (int i = 0; i < excludedEntities.size(); i++) {
                                        ExcludedEntity excludedEntity = excludedEntities.get(i);
                                        String excludedPrefix = "generalSection.excludedEntities[" + i + "]";
                                        String excludedType = excludedEntity != null ? excludedEntity.getType() : null;
                                    %>
                                        <div class="entity-card">
                                            <div class="repeater-header">
                                                <h4>Entite exclue <%= i + 1 %></h4>
                                                <button class="button button-danger" type="submit" name="action" value="remove-excluded-entity:<%= i %>">Supprimer</button>
                                            </div>
                                            <div class="mini-grid">
                                                <div class="form-field">
                                                    <label for="excluded-<%= i %>-name">Name</label>
                                                    <input id="excluded-<%= i %>-name" name="<%= excludedPrefix %>.name" type="text" maxlength="200" value="<%= html(excludedEntity != null ? excludedEntity.getName() : null) %>">
                                                </div>
                                                <div class="form-field">
                                                    <label for="excluded-<%= i %>-type">Type</label>
                                                    <select id="excluded-<%= i %>-type" name="<%= excludedPrefix %>.type">
                                                        <option value="" <%= excludedType == null ? "selected" : "" %>>Non renseigne</option>
                                                        <% if (excludedType != null && !containsOption(excludedEntityTypeOptions, excludedType)) { %>
                                                            <option value="<%= html(excludedType) %>" selected><%= html(excludedType) %> - Valeur actuelle</option>
                                                        <% } %>
                                                        <% for (ReferenceOption option : excludedEntityTypeOptions) { %>
                                                            <option value="<%= html(option.getCode()) %>" <%= selected(excludedType, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-field">
                                                    <label for="excluded-<%= i %>-change">Change</label>
                                                    <%
                                                        Boolean excludedChange = excludedEntity != null ? excludedEntity.getChangedSincePreviousYear() : null;
                                                    %>
                                                    <select id="excluded-<%= i %>-change" name="<%= excludedPrefix %>.changedSincePreviousYear">
                                                        <option value="" <%= excludedChange == null ? "selected" : "" %>>Non renseigne</option>
                                                        <option value="true" <%= selected(excludedChange, true) %>>Oui</option>
                                                        <option value="false" <%= selected(excludedChange, false) %>>Non</option>
                                                    </select>
                                                </div>
                                            </div>
                                        </div>
                                    <% } %>
                                <% } %>
                            </div>

                            <div class="form-section-title">Indicateurs et points additionnels</div>
                            <div class="form-field form-field-full">
                                <label for="general-unreported-changes">UnreportChangeCorpStr</label>
                                <select id="general-unreported-changes" name="generalSection.unreportedChangesInCorporateStructure">
                                    <option value="" <%= generalSection == null || generalSection.getUnreportedChangesInCorporateStructure() == null ? "selected" : "" %>>Non renseign&eacute;</option>
                                    <option value="true" <%= generalSection != null && Boolean.TRUE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Oui</option>
                                    <option value="false" <%= generalSection != null && Boolean.FALSE.equals(generalSection.getUnreportedChangesInCorporateStructure()) ? "selected" : "" %>>Non</option>
                                </select>
                            </div>
                            <div class="form-field form-field-full">
                                <div class="inline-note">TODO : brancher un composant AdditionalDataPoint dedie. Le modele Java existe deja, mais aucun composant reutilisable n'est encore present dans cette JSP.</div>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="button button-primary" type="submit" name="action" value="save-step">Enregistrer ce bloc</button>
                        </div>
                    </form>
                    --%>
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
<script>
(() => {
    const root = document.getElementById('general-section-accordions');
    if (!root) {
        return;
    }
    const openButton = document.getElementById('general-accordion-expand');
    const closeButton = document.getElementById('general-accordion-collapse');
    const details = () => root.querySelectorAll('details');
    if (openButton) {
        openButton.addEventListener('click', () => details().forEach((item) => {
            item.open = true;
        }));
    }
    if (closeButton) {
        closeButton.addEventListener('click', () => details().forEach((item) => {
            item.open = item.dataset.keepOpen === 'true';
        }));
    }
})();
</script>
</body>
</html>
