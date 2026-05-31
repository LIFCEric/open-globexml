<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fr.openglobexml.model.AccountingInfo" %>
<%@ page import="fr.openglobexml.model.ConstituentEntity" %>
<%@ page import="fr.openglobexml.model.DeMinimisSimplifiedNmceCalculation" %>
<%@ page import="fr.openglobexml.model.DocSpec" %>
<%@ page import="fr.openglobexml.model.EntityIdentification" %>
<%@ page import="fr.openglobexml.model.Etr" %>
<%@ page import="fr.openglobexml.model.EtrComputation" %>
<%@ page import="fr.openglobexml.model.EtrElection" %>
<%@ page import="fr.openglobexml.model.EtrException" %>
<%@ page import="fr.openglobexml.model.EtrStatus" %>
<%@ page import="fr.openglobexml.model.ExcludedEntity" %>
<%@ page import="fr.openglobexml.model.FilingEntity" %>
<%@ page import="fr.openglobexml.model.FilingInfo" %>
<%@ page import="fr.openglobexml.model.GeneralSection" %>
<%@ page import="fr.openglobexml.model.GlobeReturn" %>
<%@ page import="fr.openglobexml.model.GlobeTax" %>
<%@ page import="fr.openglobexml.model.IirAllocation" %>
<%@ page import="fr.openglobexml.model.InitialInternationalActivity" %>
<%@ page import="fr.openglobexml.model.JurisdictionSection" %>
<%@ page import="fr.openglobexml.model.JurisdictionSubgroup" %>
<%@ page import="fr.openglobexml.model.JurisdictionTaxingRight" %>
<%@ page import="fr.openglobexml.model.LowTaxConstituentEntity" %>
<%@ page import="fr.openglobexml.model.LowTaxJurisdiction" %>
<%@ page import="fr.openglobexml.model.MessageSpec" %>
<%@ page import="fr.openglobexml.model.Ownership" %>
<%@ page import="fr.openglobexml.model.OwnershipChange" %>
<%@ page import="fr.openglobexml.model.ParentEntityAllocation" %>
<%@ page import="fr.openglobexml.model.PreOwnership" %>
<%@ page import="fr.openglobexml.model.Qiir" %>
<%@ page import="fr.openglobexml.model.QiirException" %>
<%@ page import="fr.openglobexml.model.Qutpr" %>
<%@ page import="fr.openglobexml.model.ReportingPeriod" %>
<%@ page import="fr.openglobexml.model.ReportDifference" %>
<%@ page import="fr.openglobexml.model.SafeHarbourAndExclusion" %>
<%@ page import="fr.openglobexml.model.Tin" %>
<%@ page import="fr.openglobexml.model.TopUpTaxComputation" %>
<%@ page import="fr.openglobexml.model.TransitionalCbcrSafeHarbour" %>
<%@ page import="fr.openglobexml.model.Upe" %>
<%@ page import="fr.openglobexml.model.UtprJurisdiction" %>
<%@ page import="fr.openglobexml.model.UtprSafeHarbour" %>
<%@ page import="fr.openglobexml.service.docspec.DocSpecFormModel" %>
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

    private String displayValue(Object value) {
        return value == null || String.valueOf(value).isBlank() ? "Non renseigne" : String.valueOf(value);
    }

    private String dateValue(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private String dateTimeLocalValue(LocalDateTime value) {
        return value == null ? "" : value.withSecond(0).withNano(0).format(DATE_TIME_LOCAL_FORMATTER);
    }

    private String commaSeparated(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(value.trim());
        }
        return builder.toString();
    }

    private String selected(String currentValue, String optionValue) {
        return currentValue != null && currentValue.equals(optionValue) ? "selected" : "";
    }

    private String selected(Boolean currentValue, boolean optionValue) {
        return currentValue != null && currentValue.booleanValue() == optionValue ? "selected" : "";
    }

    private String decimalDisplay(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String percentageDisplay(BigDecimal value) {
        return value == null ? "" : value.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
    }

    private String countLabel(String singular, String plural, int count) {
        return count + " " + (count > 1 ? plural : singular);
    }

    private int size(List<?> values) {
        return values != null ? values.size() : 0;
    }

    private boolean hasText(Object value) {
        return value != null && !String.valueOf(value).isBlank();
    }

    private Tin primaryTin(EntityIdentification identification) {
        return identification != null && identification.getTins() != null && !identification.getTins().isEmpty()
                ? identification.getTins().get(0)
                : null;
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

    private String tinSummary(Tin tin) {
        return tin != null && hasText(tin.getValue()) ? tin.getValue() : "TIN non renseigne";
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

    private String detailsOpen(boolean shouldOpen) {
        return shouldOpen ? "open" : "";
    }

    private String completionBadge(boolean complete) {
        return complete
                ? "<span class=\"badge ok\">Complet</span>"
                : "<span class=\"badge warn\">A completer</span>";
    }

    private String optionalBadge(boolean hasValue) {
        return hasValue ? completionBadge(true) : "<span class=\"badge muted\">Optionnel</span>";
    }

    private String validationBadge(ValidationResult validationResult, String fieldPrefix, boolean complete) {
        if (hasValidationError(validationResult, fieldPrefix)) {
            return "<span class=\"badge error\">Erreur</span>";
        }
        return completionBadge(complete);
    }

    private boolean hasValidationError(ValidationResult validationResult, String fieldPrefix) {
        if (validationResult == null || fieldPrefix == null || !validationResult.hasMessages()) {
            return false;
        }
        for (ValidationMessage message : validationResult.getMessages()) {
            if (message == null || message.getFieldPath() == null) {
                continue;
            }
            if ((message.getSeverity() == ValidationSeverity.ERROR
                    || message.getSeverity() == ValidationSeverity.BLOCKING)
                    && message.getFieldPath().startsWith(fieldPrefix)) {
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

    private String renderDocSpecFields(DocSpecFormModel model, ValidationResult validationResult) {
        if (model == null) {
            return "";
        }
        DocSpec docSpec = model.getDocSpec();
        String prefix = model.getFieldPrefix();
        String validationPath = hasText(model.getValidationPath()) ? model.getValidationPath() : prefix;
        String currentDocType = docSpec != null ? docSpec.getDocTypeIndic() : null;

        StringBuilder builder = new StringBuilder();
        builder.append("<details class=\"accordion accordion-nested\" open>");
        builder.append("<summary class=\"accordion-summary\"><span><span class=\"accordion-title\">Références documentaires</span>");
        builder.append("<span class=\"accordion-subtitle\">");
        builder.append(html(model.getBlockLabel()));
        builder.append(" - DocSpec</span></span><span class=\"docspec-badges\">");
        builder.append(renderDocSpecModeBadges(currentDocType));
        builder.append(validationBadge(validationResult, validationPath, docSpec != null && docSpec.isComplete()));
        builder.append("</span></summary>");
        builder.append("<div class=\"accordion-body\"><div class=\"mini-grid\">");
        builder.append("<div class=\"field\"><label>Type de document <span class=\"required\">*</span></label><select name=\"");
        builder.append(html(prefix)).append(".docTypeIndic\"><option value=\"\">Non renseigné</option>");
        for (ReferenceOption option : model.getDocTypeIndicOptions()) {
            builder.append("<option value=\"").append(html(option.getCode())).append("\" ")
                    .append(selected(currentDocType, option.getCode())).append(">")
                    .append(html(option.getCode())).append(" - ").append(html(option.getLabel()))
                    .append("</option>");
        }
        builder.append("</select></div>");
        builder.append("<div class=\"field\"><label>Référence du document <span class=\"required\">*</span></label><input maxlength=\"200\" name=\"");
        builder.append(html(prefix)).append(".docRefId\" value=\"")
                .append(html(docSpec != null ? docSpec.getDocRefId() : null)).append("\"></div>");
        builder.append("<div class=\"field\"><label>Référence du document corrigé</label><input maxlength=\"200\" name=\"");
        builder.append(html(prefix)).append(".corrDocRefId\" value=\"")
                .append(html(docSpec != null ? docSpec.getCorrDocRefId() : null)).append("\"></div>");
        builder.append("<div class=\"note field-full\">DocTypeIndic indique si le bloc correspond à une nouvelle donnée, une correction, une suppression ou un test. DocRefId doit être unique pour chaque bloc documentaire transmis. CorrDocRefId ne doit être renseigné que lorsque le bloc corrige ou supprime un document déjà transmis.</div>");
        builder.append(renderDocRefSuggestion(model));
        builder.append("</div></div></details>");
        return builder.toString();
    }

    private String renderDocRefSuggestion(DocSpecFormModel model) {
        String explanation = model.getDocRefIdExplanation();
        boolean hasSuggestion = hasText(model.getSuggestedDocRefId());
        if (!hasSuggestion && !hasText(explanation)) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("<div class=\"note field-full docspec-suggestion\">");
        builder.append("<div><strong>Suggestion DocRefId</strong>");
        if (hasSuggestion) {
            builder.append("<br><code>").append(html(model.getSuggestedDocRefId())).append("</code>");
        }
        if (hasText(explanation)) {
            builder.append("<p class=\"muted\">").append(html(explanation)).append("</p>");
        }
        if (hasText(model.getDocRefIdFormat()) || hasText(model.getDocRefIdExample())) {
            builder.append("<p class=\"muted\">Format : ").append(html(model.getDocRefIdFormat()))
                    .append(" · Exemple : ").append(html(model.getDocRefIdExample())).append("</p>");
        }
        builder.append("</div>");
        if (model.isCanSuggestDocRefId() && hasText(model.getSuggestionAction())) {
            builder.append("<button class=\"button button-secondary\" type=\"submit\" name=\"action\" value=\"")
                    .append(html(model.getSuggestionAction())).append("\">Appliquer la suggestion</button>");
        }
        builder.append("</div>");
        return builder.toString();
    }

    private String renderDocSpecModeBadges(String docTypeIndic) {
        if (!hasText(docTypeIndic)) {
            return "";
        }
        String normalizedValue = docTypeIndic.trim();
        StringBuilder builder = new StringBuilder();
        if ("OECD1".equals(normalizedValue) || "OECD11".equals(normalizedValue)) {
            builder.append("<span class=\"badge ok\">Nouvelle donnée</span>");
        } else if ("OECD2".equals(normalizedValue) || "OECD12".equals(normalizedValue)) {
            builder.append("<span class=\"badge warn\">Correction</span>");
        } else if ("OECD3".equals(normalizedValue) || "OECD13".equals(normalizedValue)) {
            builder.append("<span class=\"badge warn\">Suppression</span>");
        } else if ("OECD0".equals(normalizedValue) || "OECD10".equals(normalizedValue)) {
            builder.append("<span class=\"badge muted\">Renvoi</span>");
        }
        if ("OECD10".equals(normalizedValue)
                || "OECD11".equals(normalizedValue)
                || "OECD12".equals(normalizedValue)
                || "OECD13".equals(normalizedValue)) {
            builder.append("<span class=\"badge muted\">Donnée de test</span>");
        }
        return builder.toString();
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
    int completionPercentage = request.getAttribute("completionPercentage") instanceof Number
            ? ((Number) request.getAttribute("completionPercentage")).intValue()
            : 0;
    ValidationResult validationResult = (ValidationResult) request.getAttribute("validationResult");
    Map<GlobeWorkflowStep, Boolean> accessibleSteps =
            (Map<GlobeWorkflowStep, Boolean>) request.getAttribute("accessibleSteps");
    if (accessibleSteps == null) {
        accessibleSteps = Collections.emptyMap();
    }
    boolean canGoPrevious = Boolean.TRUE.equals(request.getAttribute("canGoPrevious"));
    boolean canGoNext = Boolean.TRUE.equals(request.getAttribute("canGoNext"));
    String appAction = request.getContextPath() + "/app";
    String flashMessage = request.getAttribute("flashMessage") instanceof String
            ? (String) request.getAttribute("flashMessage")
            : null;

    MessageSpec messageSpec = draft != null ? draft.getMessageSpec() : null;
    FilingInfo filingInfo = (FilingInfo) request.getAttribute("filingInfo");
    if (filingInfo == null && draft != null) {
        filingInfo = draft.getFilingInfo();
    }
    FilingEntity filingEntity = filingInfo != null ? filingInfo.getFilingEntity() : null;
    AccountingInfo accountingInfo = filingInfo != null ? filingInfo.getAccountingInfo() : null;
    ReportingPeriod filingPeriod = filingInfo != null ? filingInfo.getPeriod() : null;
    DocSpec filingDocSpec = filingInfo != null ? filingInfo.getDocSpec() : null;
    GeneralSection generalSection = draft != null ? draft.getGeneralSection() : null;
    DocSpec generalDocSpec = generalSection != null ? generalSection.getDocSpec() : null;
    List<JurisdictionSection> jurisdictionSections =
            (List<JurisdictionSection>) request.getAttribute("jurisdictionSections");
    if (jurisdictionSections == null && draft != null) {
        jurisdictionSections = draft.getJurisdictionSections();
    }
    if (jurisdictionSections == null) {
        jurisdictionSections = Collections.emptyList();
    }

    List<ReferenceOption> messageTypeIndicOptions =
            (List<ReferenceOption>) request.getAttribute("messageTypeIndicOptions");
    List<ReferenceOption> docTypeIndicOptions =
            (List<ReferenceOption>) request.getAttribute("docTypeIndicOptions");
    DocSpecFormModel filingDocSpecForm = (DocSpecFormModel) request.getAttribute("filingDocSpecForm");
    DocSpecFormModel generalDocSpecForm = (DocSpecFormModel) request.getAttribute("generalDocSpecForm");
    List<DocSpecFormModel> jurisdictionDocSpecForms =
            (List<DocSpecFormModel>) request.getAttribute("jurisdictionDocSpecForms");
    List<ReferenceOption> commonCountryCodes =
            (List<ReferenceOption>) request.getAttribute("commonCountryCodes");
    List<ReferenceOption> commonCurrencyCodes =
            (List<ReferenceOption>) request.getAttribute("commonCurrencyCodes");
    List<ReferenceOption> tinTypeOptions = (List<ReferenceOption>) request.getAttribute("tinTypeOptions");
    List<ReferenceOption> safeHarbourOptions =
            (List<ReferenceOption>) request.getAttribute("safeHarbourOptions");
    List<ReferenceOption> typeOfSubGroupOptions =
            (List<ReferenceOption>) request.getAttribute("typeOfSubGroupOptions");
    List<ReferenceOption> etrTypeOfSubGroupOptions =
            (List<ReferenceOption>) request.getAttribute("etrTypeOfSubGroupOptions");
    List<ReferenceOption> deMinimisSimpleBasisOptions =
            (List<ReferenceOption>) request.getAttribute("deMinimisSimpleBasisOptions");
    List<ReferenceOption> rulesOptions = (List<ReferenceOption>) request.getAttribute("rulesOptions");
    List<ReferenceOption> globeStatusOptions = (List<ReferenceOption>) request.getAttribute("globeStatusOptions");
    List<ReferenceOption> ownershipTypeOptions = (List<ReferenceOption>) request.getAttribute("ownershipTypeOptions");
    List<ReferenceOption> excludedUpeStatusOptions =
            (List<ReferenceOption>) request.getAttribute("excludedUpeStatusOptions");
    List<ReferenceOption> excludedEntityTypeOptions =
            (List<ReferenceOption>) request.getAttribute("excludedEntityTypeOptions");
    List<ReferenceOption> popeIpeOptions = (List<ReferenceOption>) request.getAttribute("popeIpeOptions");
    List<ReferenceOption> preGlobeStatusOptions =
            (List<ReferenceOption>) request.getAttribute("preGlobeStatusOptions");
    if (messageTypeIndicOptions == null) messageTypeIndicOptions = Collections.emptyList();
    if (docTypeIndicOptions == null) docTypeIndicOptions = Collections.emptyList();
    if (jurisdictionDocSpecForms == null) jurisdictionDocSpecForms = Collections.emptyList();
    if (commonCountryCodes == null) commonCountryCodes = Collections.emptyList();
    if (commonCurrencyCodes == null) commonCurrencyCodes = Collections.emptyList();
    if (tinTypeOptions == null) tinTypeOptions = Collections.emptyList();
    if (safeHarbourOptions == null) safeHarbourOptions = Collections.emptyList();
    if (typeOfSubGroupOptions == null) typeOfSubGroupOptions = Collections.emptyList();
    if (etrTypeOfSubGroupOptions == null) etrTypeOfSubGroupOptions = Collections.emptyList();
    if (deMinimisSimpleBasisOptions == null) deMinimisSimpleBasisOptions = Collections.emptyList();
    if (rulesOptions == null) rulesOptions = Collections.emptyList();
    if (globeStatusOptions == null) globeStatusOptions = Collections.emptyList();
    if (ownershipTypeOptions == null) ownershipTypeOptions = Collections.emptyList();
    if (excludedUpeStatusOptions == null) excludedUpeStatusOptions = Collections.emptyList();
    if (excludedEntityTypeOptions == null) excludedEntityTypeOptions = Collections.emptyList();
    if (popeIpeOptions == null) popeIpeOptions = Collections.emptyList();
    if (preGlobeStatusOptions == null) preGlobeStatusOptions = Collections.emptyList();

    int summaryCount = draft != null && draft.getSummaries() != null ? draft.getSummaries().size() : 0;
    int jurisdictionCount = draft != null && draft.getJurisdictionSections() != null ? draft.getJurisdictionSections().size() : 0;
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
            --ink: #172033;
            --muted: #647084;
            --line: #d8dde8;
            --page: #f6f8fb;
            --panel: #ffffff;
            --primary: #2457c5;
            --accent: #1f8a70;
            --danger: #b42318;
            --warning: #946200;
        }
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            color: var(--ink);
            background: var(--page);
        }
        button, input, select, textarea { font: inherit; }
        textarea { resize: vertical; min-height: 82px; }
        .page { width: min(1240px, calc(100% - 32px)); margin: 0 auto; padding: 26px 0; }
        .topbar, .actions, .step-actions, .accordion-controls, .accordion-actions {
            display: flex; flex-wrap: wrap; gap: 10px; align-items: center;
        }
        .topbar { justify-content: space-between; margin-bottom: 18px; }
        h1 { margin: 0; font-size: 2.1rem; letter-spacing: 0; }
        h2 { margin: 0 0 12px; font-size: 1.05rem; }
        h3 { margin: 0 0 12px; font-size: 1rem; }
        .subtitle, .muted { color: var(--muted); }
        .layout { display: grid; grid-template-columns: 300px minmax(0, 1fr); gap: 20px; align-items: start; }
        .panel, .sidebar, .messages-panel {
            border: 1px solid var(--line);
            border-radius: 8px;
            background: var(--panel);
            box-shadow: 0 12px 28px rgba(23, 32, 51, 0.06);
        }
        .sidebar, .panel, .messages-panel { padding: 18px; }
        .sidebar { position: sticky; top: 20px; }
        .progress-track { height: 10px; border-radius: 999px; background: #e7ebf3; overflow: hidden; }
        .progress-fill { height: 100%; background: var(--accent); }
        .workflow { display: grid; gap: 8px; margin-top: 16px; }
        .workflow form { margin: 0; }
        .workflow button {
            width: 100%; min-height: 48px; border: 1px solid var(--line); border-radius: 8px;
            background: #fff; text-align: left; cursor: pointer; padding: 8px 10px;
        }
        .workflow button.current { border-color: var(--primary); box-shadow: inset 4px 0 0 var(--primary); background: #f3f7ff; }
        .workflow button:disabled { opacity: 0.5; cursor: not-allowed; }
        .button {
            min-height: 40px; border: 1px solid transparent; border-radius: 6px; padding: 0 14px;
            font-weight: 700; cursor: pointer; background: #fff;
        }
        .button-primary { color: #fff; background: var(--primary); border-color: var(--primary); }
        .button-secondary { color: var(--primary); border-color: var(--line); }
        .button-danger { color: var(--danger); border-color: #f1b8b3; }
        .button:disabled { opacity: 0.5; cursor: not-allowed; }
        .flash { margin: 0 0 14px; padding: 12px; border-left: 4px solid var(--accent); background: #f2fbf7; color: #17644f; }
        .field-grid, .mini-grid, .stats { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; }
        .field-grid { margin: 16px 0; grid-template-columns: repeat(2, minmax(0, 1fr)); }
        .field-item, .empty, .note {
            border: 1px solid var(--line); border-radius: 8px; background: #fbfcff; padding: 12px;
        }
        .field { display: grid; gap: 6px; }
        .field-full { grid-column: 1 / -1; }
        label { font-weight: 800; font-size: 0.9rem; }
        input, select, textarea {
            width: 100%; min-height: 40px; border: 1px solid var(--line); border-radius: 6px;
            padding: 8px 10px; background: #fff; color: var(--ink);
        }
        .required { color: var(--danger); }
        .block-form { margin-top: 18px; padding-top: 16px; border-top: 1px solid var(--line); }
        .form-actions { margin-top: 14px; display: flex; justify-content: flex-end; }
        .accordion-stack { display: grid; gap: 12px; }
        details.accordion { border: 1px solid var(--line); border-radius: 8px; background: #fbfcff; overflow: hidden; }
        details.accordion[open] { background: #fff; }
        summary { cursor: pointer; list-style: none; }
        summary::-webkit-details-marker { display: none; }
        .accordion-summary {
            display: flex; gap: 12px; align-items: center; justify-content: space-between;
            min-height: 54px; padding: 12px 14px;
        }
        .accordion-summary::before {
            content: "+"; width: 22px; height: 22px; border: 1px solid var(--line); border-radius: 50%;
            display: inline-flex; align-items: center; justify-content: center; color: var(--primary); background: #fff; font-weight: 800;
        }
        details[open] > .accordion-summary::before { content: "-"; }
        .accordion-title { display: block; font-weight: 800; }
        .accordion-subtitle { display: block; color: var(--muted); font-size: 0.84rem; margin-top: 3px; }
        .accordion-body { display: grid; gap: 12px; padding: 0 14px 14px; }
        .accordion-actions { justify-content: flex-end; padding: 0 14px 12px; }
        .accordion-nested { margin-top: 4px; }
        .badge { display: inline-flex; min-height: 24px; align-items: center; border-radius: 999px; padding: 0 9px; font-size: 0.76rem; font-weight: 800; border: 1px solid var(--line); }
        .badge.ok { color: #17644f; background: #f2fbf7; border-color: #cfe5dc; }
        .badge.warn { color: var(--warning); background: #fff9e8; border-color: #f2dfac; }
        .badge.error { color: var(--danger); background: #fff5f3; border-color: #f1b8b3; }
        .badge.muted { color: var(--muted); background: #f6f8fb; }
        .docspec-badges, .docspec-suggestion { display: flex; flex-wrap: wrap; gap: 8px; align-items: center; justify-content: flex-end; }
        .docspec-suggestion { justify-content: space-between; }
        .docspec-suggestion p { margin: 6px 0 0; }
        code { overflow-wrap: anywhere; }
        .messages-list { display: grid; gap: 10px; padding: 0; margin: 0; list-style: none; }
        .validation-message { border-left: 4px solid var(--line); padding: 10px 12px; background: #fbfcff; }
        .validation-message.error, .validation-message.blocking { border-left-color: var(--danger); }
        .validation-message.warning { border-left-color: var(--warning); }
        .validation-message.info { border-left-color: var(--primary); }
        .message-severity { font-weight: 800; font-size: 0.75rem; color: var(--muted); }
        .message-text { margin: 4px 0; }
        .message-path { color: var(--muted); font-family: Consolas, monospace; font-size: 0.8rem; }
        @media (max-width: 820px) {
            .layout, .field-grid, .mini-grid, .stats { grid-template-columns: 1fr; }
            .sidebar { position: static; }
            .button, .actions form, .step-actions form { width: 100%; }
        }
    </style>
</head>
<body>
<div class="page">
    <header class="topbar">
        <div>
            <h1>Open GloBeXML</h1>
            <div class="subtitle">Espace de preparation de la declaration</div>
        </div>
        <div class="actions">
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="new-draft">
                <button class="button button-primary" type="submit">Nouveau brouillon</button>
            </form>
            <form action="<%= html(appAction) %>" method="post">
                <input type="hidden" name="action" value="reset-draft">
                <button class="button button-secondary" type="submit">Reinitialiser</button>
            </form>
        </div>
    </header>

    <% if (flashMessage != null && !flashMessage.isBlank()) { %>
        <div class="flash"><%= html(flashMessage) %></div>
    <% } %>

    <div class="layout">
        <aside class="sidebar">
            <h2>Workflow</h2>
            <div class="progress-track"><div class="progress-fill" style="width: <%= completionPercentage %>%;"></div></div>
            <div class="muted" style="margin-top: 8px;"><%= completionPercentage %>% complete</div>
            <div class="workflow">
                <% for (GlobeWorkflowStep step : workflowSteps) {
                    boolean accessible = Boolean.TRUE.equals(accessibleSteps.get(step));
                %>
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="go-step">
                        <input type="hidden" name="step" value="<%= html(step.getCode()) %>">
                        <button type="submit" class="<%= step == currentStep ? "current" : "" %>" <%= accessible ? "" : "disabled" %>>
                            <strong><%= html(step.getLabel()) %></strong><br>
                            <span class="muted"><%= html(step.getDescription()) %></span>
                        </button>
                    </form>
                <% } %>
            </div>
        </aside>

        <main style="display:grid;gap:18px;">
            <section class="panel">
                <h2><%= html(currentStep.getLabel()) %></h2>
                <p class="muted"><%= html(currentStep.getDescription()) %></p>

                <% if (currentStep == GlobeWorkflowStep.WELCOME) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Brouillon</strong><br><span class="muted">Creez ou poursuivez une declaration en session.</span></div>
                        <div class="field-item"><strong>Sections</strong><br><span class="muted"><%= summaryCount %> syntheses, <%= jurisdictionCount %> juridictions, <%= utprCount %> UTPR.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.MESSAGE_SPEC) { %>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="save-step">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <div class="mini-grid">
                            <div class="field"><label>TransmittingCountry <span class="required">*</span></label><input name="messageSpec.transmittingCountry" maxlength="2" value="<%= html(messageSpec != null ? messageSpec.getTransmittingCountry() : null) %>"></div>
                            <div class="field"><label>ReceivingCountry <span class="required">*</span></label><input name="messageSpec.receivingCountry" maxlength="2" value="<%= html(messageSpec != null ? messageSpec.getReceivingCountry() : null) %>"></div>
                            <div class="field"><label>MessageType <span class="required">*</span></label><input name="messageSpec.messageType" value="<%= html(messageSpec != null ? messageSpec.getMessageType() : null) %>"></div>
                            <div class="field"><label>MessageTypeIndic <span class="required">*</span></label><select name="messageSpec.messageTypeIndic">
                                <option value="">Non renseigne</option>
                                <% String messageTypeIndic = messageSpec != null ? messageSpec.getMessageTypeIndic() : null;
                                for (ReferenceOption option : messageTypeIndicOptions) { %>
                                    <option value="<%= html(option.getCode()) %>" <%= selected(messageTypeIndic, option.getCode()) %>><%= html(option.getCode()) %> - <%= html(option.getLabel()) %></option>
                                <% } %>
                            </select></div>
                            <div class="field"><label>MessageRefId <span class="required">*</span></label><input name="messageSpec.messageRefId" maxlength="200" value="<%= html(messageSpec != null ? messageSpec.getMessageRefId() : null) %>"></div>
                            <div class="field"><label>ReportingPeriod <span class="required">*</span></label><input type="date" name="messageSpec.reportingPeriod" value="<%= html(dateValue(messageSpec != null ? messageSpec.getReportingPeriod() : null)) %>"></div>
                            <div class="field"><label>Timestamp <span class="required">*</span></label><input type="datetime-local" name="messageSpec.timestamp" value="<%= html(dateTimeLocalValue(messageSpec != null ? messageSpec.getTimestamp() : null)) %>"></div>
                            <div class="field"><label>SendingEntityIN</label><input name="messageSpec.sendingEntityIn" value="<%= html(messageSpec != null ? messageSpec.getSendingEntityIn() : null) %>"></div>
                            <div class="field field-full"><label>Contact</label><textarea name="messageSpec.contact"><%= html(messageSpec != null ? messageSpec.getContact() : null) %></textarea></div>
                            <div class="field field-full"><label>Warning</label><textarea name="messageSpec.warning"><%= html(messageSpec != null ? messageSpec.getWarning() : null) %></textarea></div>
                        </div>
                        <div class="form-actions"><button class="button button-primary" type="submit">Enregistrer ce bloc</button></div>
                    </form>
                <% } else if (currentStep == GlobeWorkflowStep.FILING_INFO) { %>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="save-step">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <%= renderDocSpecFields(filingDocSpecForm, validationResult) %>
                        <div class="mini-grid">
                            <div class="field"><label>Name <span class="required">*</span></label><input name="filingInfo.filingEntity.name" value="<%= html(filingEntity != null ? filingEntity.getName() : null) %>"></div>
                            <div class="field"><label>TIN <span class="required">*</span></label><input name="filingInfo.filingEntity.tin" value="<%= html(filingEntity != null ? filingEntity.getTin() : null) %>"></div>
                            <div class="field"><label>TIN issuedBy</label><input name="filingInfo.filingEntity.tinIssuedBy" maxlength="2" value="<%= html(filingEntity != null ? filingEntity.getTinIssuedBy() : null) %>"></div>
                            <div class="field"><label>TypeOfTIN</label><input name="filingInfo.filingEntity.tinType" value="<%= html(filingEntity != null ? filingEntity.getTinType() : null) %>"></div>
                            <div class="field"><label>ResCountryCode <span class="required">*</span></label><input name="filingInfo.filingEntity.residenceCountryCode" maxlength="2" value="<%= html(filingEntity != null ? filingEntity.getResidenceCountryCode() : null) %>"></div>
                            <div class="field"><label>Role <span class="required">*</span></label><input name="filingInfo.filingEntity.role" value="<%= html(filingEntity != null ? filingEntity.getRole() : null) %>"></div>
                            <div class="field"><label>NameMNE <span class="required">*</span></label><input name="filingInfo.mneGroupName" value="<%= html(filingInfo != null ? filingInfo.getMneGroupName() : null) %>"></div>
                            <div class="field"><label>CFSofUPE <span class="required">*</span></label><input name="filingInfo.accountingInfo.consolidatedFinancialStatementType" value="<%= html(accountingInfo != null ? accountingInfo.getConsolidatedFinancialStatementType() : null) %>"></div>
                            <div class="field"><label>FAS <span class="required">*</span></label><input name="filingInfo.accountingInfo.financialAccountingStandard" value="<%= html(accountingInfo != null ? accountingInfo.getFinancialAccountingStandard() : null) %>"></div>
                            <div class="field"><label>Currency <span class="required">*</span></label><input name="filingInfo.accountingInfo.currencyCode" maxlength="3" value="<%= html(accountingInfo != null ? accountingInfo.getCurrencyCode() : null) %>"></div>
                            <div class="field"><label>Period Start</label><input type="date" name="filingInfo.period.startDate" value="<%= html(dateValue(filingPeriod != null ? filingPeriod.getStartDate() : null)) %>"></div>
                            <div class="field"><label>Period End</label><input type="date" name="filingInfo.period.endDate" value="<%= html(dateValue(filingPeriod != null ? filingPeriod.getEndDate() : null)) %>"></div>
                            <div class="field field-full"><label>AdditionalInfo</label><textarea name="filingInfo.additionalInfo"><%= html(filingInfo != null ? filingInfo.getAdditionalInfo() : null) %></textarea></div>
                        </div>
                        <div class="form-actions"><button class="button button-primary" type="submit">Enregistrer ce bloc</button></div>
                    </form>
                <% } else if (currentStep == GlobeWorkflowStep.GENERAL_SECTION) { %>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <datalist id="country-options"><% for (ReferenceOption option : commonCountryCodes) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="tin-type-options"><% for (ReferenceOption option : tinTypeOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="rules-options"><% for (ReferenceOption option : rulesOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="globe-status-options"><% for (ReferenceOption option : globeStatusOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="ownership-type-options"><% for (ReferenceOption option : ownershipTypeOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="excluded-type-options"><% for (ReferenceOption option : excludedEntityTypeOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <div class="accordion-controls">
                            <button class="button button-secondary" type="button" data-open-all="general-accordions">Tout ouvrir</button>
                            <button class="button button-secondary" type="button" data-close-all="general-accordions">Tout replier</button>
                        </div>
                        <div id="general-accordions" class="accordion-stack">
                            <%= renderDocSpecFields(generalDocSpecForm, validationResult) %>
                            <details class="accordion" open data-keep-open="true">
                                <summary class="accordion-summary"><span><span class="accordion-title">Juridictions destinataires</span><span class="accordion-subtitle">RecJurCode</span></span><span><%= validationBadge(validationResult, "generalSection.recipientJurisdictionCodes", generalSection != null && generalSection.getRecipientJurisdictionCodes() != null && !generalSection.getRecipientJurisdictionCodes().isEmpty()) %></span></summary>
                                <div class="accordion-body">
                                    <div class="mini-grid">
                                        <div class="field field-full"><label>RecJurCode <span class="required">*</span></label><input name="generalSection.recipientJurisdictionCodes" value="<%= html(commaSeparated(generalSection != null ? generalSection.getRecipientJurisdictionCodes() : null)) %>" list="country-options"></div>
                                    </div>
                                </div>
                            </details>
                            <%
                                List<Upe> upes = generalSection != null ? generalSection.getUltimateParentEntities() : Collections.emptyList();
                                List<ConstituentEntity> ces = generalSection != null ? generalSection.getConstituentEntities() : Collections.emptyList();
                                List<ExcludedEntity> excludedEntities = generalSection != null ? generalSection.getExcludedEntities() : Collections.emptyList();
                            %>
                            <details class="accordion" <%= detailsOpen(upes == null || upes.isEmpty()) %>>
                                <summary class="accordion-summary"><span><span class="accordion-title">Entites meres ultimes</span><span class="accordion-subtitle"><%= html(countLabel("UPE", "UPE", size(upes))) %></span></span><span><%= validationBadge(validationResult, "generalSection.ultimateParentEntities", upes != null && !upes.isEmpty()) %></span></summary>
                                <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-upe" type="submit">Ajouter une UPE</button></div>
                                <div class="accordion-body">
                                    <% if (upes == null || upes.isEmpty()) { %><div class="empty">Aucune UPE.</div><% } else { for (int i = 0; i < upes.size(); i++) { Upe upe = upes.get(i); EntityIdentification id = upe != null ? upe.getIdentification() : null; Tin tin = primaryTin(id); String prefix = "generalSection.ultimateParentEntities[" + i + "]"; %>
                                        <details class="accordion accordion-nested" open>
                                            <summary class="accordion-summary"><span><span class="accordion-title">UPE <%= i + 1 %> - <%= html(displayValue(id != null ? id.getName() : null)) %></span><span class="accordion-subtitle"><%= html(tinSummary(tin)) %></span></span><span><%= validationBadge(validationResult, prefix, upe != null && upe.isComplete()) %></span></summary>
                                            <div class="accordion-actions"><button class="button button-danger" name="action" value="remove-upe:<%= i %>" type="submit">Supprimer</button></div>
                                            <div class="accordion-body"><div class="mini-grid">
                                                <div class="field"><label>Type UPE</label><select name="<%= prefix %>.excludedEntity"><option value="">Non renseigne</option><option value="false" <%= selected(upe != null ? upe.getExcludedEntity() : null, false) %>>OtherUPE</option><option value="true" <%= selected(upe != null ? upe.getExcludedEntity() : null, true) %>>ExcludedUPE</option></select></div>
                                                <div class="field"><label>ExcludedUPEStatus</label><input name="<%= prefix %>.excludedUpeStatus" value="<%= html(upe != null ? upe.getExcludedUpeStatus() : null) %>"></div>
                                                <div class="field"><label>Art10.3.5</label><input name="<%= prefix %>.article1035JurisdictionCode" value="<%= html(upe != null ? upe.getArticle1035JurisdictionCode() : null) %>" list="country-options"></div>
                                                <div class="field"><label>Name</label><input name="<%= prefix %>.identification.name" value="<%= html(id != null ? id.getName() : null) %>"></div>
                                                <div class="field"><label>ResCountryCode</label><input name="<%= prefix %>.identification.residenceCountryCodes" value="<%= html(commaSeparated(id != null ? id.getResidenceCountryCodes() : null)) %>" list="country-options"></div>
                                                <div class="field"><label>TIN</label><input name="<%= prefix %>.identification.tins[0].value" value="<%= html(tinValue(tin)) %>"></div>
                                                <div class="field"><label>TIN issuedBy</label><input name="<%= prefix %>.identification.tins[0].issuedBy" value="<%= html(tinIssuedBy(tin)) %>" list="country-options"></div>
                                                <div class="field"><label>TypeOfTIN</label><input name="<%= prefix %>.identification.tins[0].typeOfTin" value="<%= html(tinType(tin)) %>" list="tin-type-options"></div>
                                                <div class="field"><label>Rules</label><input name="<%= prefix %>.identification.rules" value="<%= html(commaSeparated(id != null ? id.getRules() : null)) %>" list="rules-options"></div>
                                                <div class="field"><label>GlobeStatus</label><input name="<%= prefix %>.identification.globeStatuses" value="<%= html(commaSeparated(id != null ? id.getGlobeStatuses() : null)) %>" list="globe-status-options"></div>
                                            </div></div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>
                            <details class="accordion" <%= detailsOpen(ces == null || ces.isEmpty()) %>>
                                <summary class="accordion-summary"><span><span class="accordion-title">Entites constitutives</span><span class="accordion-subtitle"><%= html(countLabel("CE", "CE", size(ces))) %></span></span><span><%= validationBadge(validationResult, "generalSection.constituentEntities", ces != null) %></span></summary>
                                <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-ce" type="submit">Ajouter une CE</button></div>
                                <div class="accordion-body">
                                    <% if (ces == null || ces.isEmpty()) { %><div class="empty">Aucune CE.</div><% } else { for (int i = 0; i < ces.size(); i++) { ConstituentEntity ce = ces.get(i); EntityIdentification id = ce != null ? ce.getIdentification() : null; Tin tin = primaryTin(id); String prefix = "generalSection.constituentEntities[" + i + "]"; List<Ownership> ownerships = ce != null ? ce.getOwnerships() : Collections.emptyList(); List<OwnershipChange> changes = ce != null ? ce.getOwnershipChanges() : Collections.emptyList(); Qiir qiir = ce != null ? ce.getQiir() : null; QiirException qiirException = qiir != null ? qiir.getException() : null; Qutpr qutpr = ce != null ? ce.getQutpr() : null; %>
                                        <details class="accordion accordion-nested" open>
                                            <summary class="accordion-summary"><span><span class="accordion-title">CE <%= i + 1 %> - <%= html(displayValue(id != null ? id.getName() : null)) %></span><span class="accordion-subtitle"><%= html(tinSummary(tin)) %></span></span><span><%= validationBadge(validationResult, prefix, ce != null && ce.isComplete()) %></span></summary>
                                            <div class="accordion-actions"><button class="button button-danger" name="action" value="remove-ce:<%= i %>" type="submit">Supprimer</button></div>
                                            <div class="accordion-body">
                                                <div class="mini-grid">
                                                    <div class="field"><label>Name</label><input name="<%= prefix %>.identification.name" value="<%= html(id != null ? id.getName() : null) %>"></div>
                                                    <div class="field"><label>ResCountryCode</label><input name="<%= prefix %>.identification.residenceCountryCodes" value="<%= html(commaSeparated(id != null ? id.getResidenceCountryCodes() : null)) %>" list="country-options"></div>
                                                    <div class="field"><label>TIN</label><input name="<%= prefix %>.identification.tins[0].value" value="<%= html(tinValue(tin)) %>"></div>
                                                    <div class="field"><label>TIN issuedBy</label><input name="<%= prefix %>.identification.tins[0].issuedBy" value="<%= html(tinIssuedBy(tin)) %>" list="country-options"></div>
                                                    <div class="field"><label>TypeOfTIN</label><input name="<%= prefix %>.identification.tins[0].typeOfTin" value="<%= html(tinType(tin)) %>" list="tin-type-options"></div>
                                                    <div class="field"><label>Rules</label><input name="<%= prefix %>.identification.rules" value="<%= html(commaSeparated(id != null ? id.getRules() : null)) %>" list="rules-options"></div>
                                                    <div class="field"><label>GlobeStatus</label><input name="<%= prefix %>.identification.globeStatuses" value="<%= html(commaSeparated(id != null ? id.getGlobeStatuses() : null)) %>" list="globe-status-options"></div>
                                                </div>
                                                <details class="accordion accordion-nested" open>
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Detentions</span><span class="accordion-subtitle"><%= html(countLabel("detention", "detentions", size(ownerships))) %></span></span></summary>
                                                    <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-ownership:<%= i %>" type="submit">Ajouter une detention</button></div>
                                                    <div class="accordion-body">
                                                        <% if (ownerships != null) { for (int j = 0; j < ownerships.size(); j++) { Ownership ownership = ownerships.get(j); Tin ownerTin = ownership != null ? ownership.getOwnerTinDetail() : null; String ownershipPrefix = prefix + ".ownerships[" + j + "]"; %>
                                                            <details class="accordion accordion-nested" open>
                                                                <summary class="accordion-summary"><span><span class="accordion-title">Detention <%= j + 1 %></span><span class="accordion-subtitle"><%= html(displayValue(ownership != null ? ownership.getOwnershipType() : null)) %></span></span></summary>
                                                                <div class="accordion-actions"><button class="button button-danger" name="action" value="remove-ownership:<%= i %>:<%= j %>" type="submit">Supprimer</button></div>
                                                                <div class="accordion-body"><div class="mini-grid">
                                                                    <div class="field"><label>OwnershipType</label><input name="<%= ownershipPrefix %>.ownershipType" value="<%= html(ownership != null ? ownership.getOwnershipType() : null) %>" list="ownership-type-options"></div>
                                                                    <div class="field"><label>Owner TIN</label><input name="<%= ownershipPrefix %>.ownerTinDetail.value" value="<%= html(tinValue(ownerTin)) %>"></div>
                                                                    <div class="field"><label>Owner issuedBy</label><input name="<%= ownershipPrefix %>.ownerTinDetail.issuedBy" value="<%= html(tinIssuedBy(ownerTin)) %>" list="country-options"></div>
                                                                    <div class="field"><label>OwnershipPercentage (%)</label><input type="number" step="0.0001" name="<%= ownershipPrefix %>.ownershipPercentage" value="<%= html(percentageDisplay(ownership != null ? ownership.getOwnershipPercentage() : null)) %>"></div>
                                                                </div></div>
                                                            </details>
                                                        <% } } %>
                                                    </div>
                                                </details>
                                                <details class="accordion accordion-nested">
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Changements pendant l'exercice</span><span class="accordion-subtitle"><%= html(countLabel("changement", "changements", size(changes))) %></span></span></summary>
                                                    <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-ownership-change:<%= i %>" type="submit">Ajouter un changement</button></div>
                                                    <div class="accordion-body">
                                                        <% if (changes != null) { for (int j = 0; j < changes.size(); j++) { OwnershipChange change = changes.get(j); String changePrefix = prefix + ".ownershipChanges[" + j + "]"; List<PreOwnership> pres = change != null ? change.getPreOwnerships() : Collections.emptyList(); %>
                                                            <details class="accordion accordion-nested" open>
                                                                <summary class="accordion-summary"><span><span class="accordion-title">Changement <%= j + 1 %></span><span class="accordion-subtitle"><%= html(dateValue(change != null ? change.getChangeDate() : null)) %></span></span></summary>
                                                                <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-pre-ownership:<%= i %>:<%= j %>" type="submit">Ajouter PreOwnership</button><button class="button button-danger" name="action" value="remove-ownership-change:<%= i %>:<%= j %>" type="submit">Supprimer</button></div>
                                                                <div class="accordion-body">
                                                                    <div class="mini-grid">
                                                                        <div class="field"><label>ChangeDate</label><input type="date" name="<%= changePrefix %>.changeDate" value="<%= html(dateValue(change != null ? change.getChangeDate() : null)) %>"></div>
                                                                        <div class="field"><label>PreGlobeStatus</label><input name="<%= changePrefix %>.preGlobeStatuses" value="<%= html(commaSeparated(change != null ? change.getPreGlobeStatuses() : null)) %>" list="globe-status-options"></div>
                                                                    </div>
                                                                    <% if (pres != null) { for (int k = 0; k < pres.size(); k++) { PreOwnership pre = pres.get(k); Tin preTin = pre != null ? pre.getTin() : null; String prePrefix = changePrefix + ".preOwnerships[" + k + "]"; %>
                                                                        <div class="field-grid">
                                                                            <div class="field"><label>Pre OwnershipType</label><input name="<%= prePrefix %>.ownershipType" value="<%= html(pre != null ? pre.getOwnershipType() : null) %>" list="ownership-type-options"></div>
                                                                            <div class="field"><label>Pre TIN</label><input name="<%= prePrefix %>.tin.value" value="<%= html(tinValue(preTin)) %>"></div>
                                                                            <div class="field"><label>PreOwnershipPercentage (%)</label><input type="number" step="0.0001" name="<%= prePrefix %>.preOwnershipPercentage" value="<%= html(percentageDisplay(pre != null ? pre.getPreOwnershipPercentage() : null)) %>"></div>
                                                                            <div class="field"><label>&nbsp;</label><button class="button button-danger" name="action" value="remove-pre-ownership:<%= i %>:<%= j %>:<%= k %>" type="submit">Supprimer PreOwnership</button></div>
                                                                        </div>
                                                                    <% } } %>
                                                                </div>
                                                            </details>
                                                        <% } } %>
                                                    </div>
                                                </details>
                                                <details class="accordion accordion-nested">
                                                    <summary class="accordion-summary"><span><span class="accordion-title">QIIR / QUTPR</span><span class="accordion-subtitle">Blocs optionnels</span></span></summary>
                                                    <div class="accordion-body"><div class="mini-grid">
                                                        <div class="field"><label>QIIR POPE/IPE</label><input name="<%= prefix %>.qiir.popeIpe" value="<%= html(qiir != null ? qiir.getPopeIpe() : null) %>"></div>
                                                        <div class="field"><label>QIIR exceptionRule</label><input name="<%= prefix %>.qiir.exception.exceptionRule" value="<%= html(qiirException != null ? qiirException.getExceptionRule() : null) %>"></div>
                                                        <div class="field"><label>QIIR exception TIN</label><input name="<%= prefix %>.qiir.exception.tin.value" value="<%= html(tinValue(qiirException != null ? qiirException.getTin() : null)) %>"></div>
                                                        <div class="field"><label>QUTPR Art9.3</label><select name="<%= prefix %>.qutpr.art93"><option value="">Non renseigne</option><option value="true" <%= selected(qutpr != null ? qutpr.getArt93() : null, true) %>>Oui</option><option value="false" <%= selected(qutpr != null ? qutpr.getArt93() : null, false) %>>Non</option></select></div>
                                                        <div class="field"><label>QUTPR AggregateOwnership (%)</label><input type="number" step="0.0001" name="<%= prefix %>.qutpr.aggregateOwnership" value="<%= html(percentageDisplay(qutpr != null ? qutpr.getAggregateOwnership() : null)) %>"></div>
                                                        <div class="field"><label>QUTPR UPEOwnership</label><select name="<%= prefix %>.qutpr.upeOwnership"><option value="">Non renseigne</option><option value="true" <%= selected(qutpr != null ? qutpr.getUpeOwnership() : null, true) %>>Oui</option><option value="false" <%= selected(qutpr != null ? qutpr.getUpeOwnership() : null, false) %>>Non</option></select></div>
                                                    </div></div>
                                                </details>
                                            </div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>
                            <details class="accordion">
                                <summary class="accordion-summary"><span><span class="accordion-title">Entites exclues et informations additionnelles</span><span class="accordion-subtitle"><%= html(countLabel("entite", "entites", size(excludedEntities))) %></span></span><span><%= optionalBadge(excludedEntities != null && !excludedEntities.isEmpty()) %></span></summary>
                                <div class="accordion-actions"><button class="button button-secondary" name="action" value="add-excluded-entity" type="submit">Ajouter une entite exclue</button></div>
                                <div class="accordion-body">
                                    <% if (excludedEntities != null) { for (int i = 0; i < excludedEntities.size(); i++) { ExcludedEntity entity = excludedEntities.get(i); String prefix = "generalSection.excludedEntities[" + i + "]"; %>
                                        <div class="field-grid">
                                            <div class="field"><label>Name</label><input name="<%= prefix %>.name" value="<%= html(entity != null ? entity.getName() : null) %>"></div>
                                            <div class="field"><label>Type</label><input name="<%= prefix %>.type" value="<%= html(entity != null ? entity.getType() : null) %>" list="excluded-type-options"></div>
                                            <div class="field"><label>Change</label><select name="<%= prefix %>.changedSincePreviousYear"><option value="">Non renseigne</option><option value="true" <%= selected(entity != null ? entity.getChangedSincePreviousYear() : null, true) %>>Oui</option><option value="false" <%= selected(entity != null ? entity.getChangedSincePreviousYear() : null, false) %>>Non</option></select></div>
                                            <div class="field"><label>&nbsp;</label><button class="button button-danger" name="action" value="remove-excluded-entity:<%= i %>" type="submit">Supprimer</button></div>
                                        </div>
                                    <% } } %>
                                    <div class="field"><label>AdditionalInfo</label><textarea name="generalSection.additionalInfo"><%= html(generalSection != null ? generalSection.getAdditionalInfo() : null) %></textarea></div>
                                </div>
                            </details>
                        </div>
                        <div class="form-actions"><button class="button button-primary" type="submit" name="action" value="save-step">Enregistrer ce bloc</button></div>
                    </form>
                <% } else if (currentStep == GlobeWorkflowStep.SUMMARY) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Synthese par juridiction</strong><br><span class="muted">Ce formulaire sera enrichi apres les blocs principaux.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.JURISDICTION_SECTION) { %>
                    <form class="block-form" action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <datalist id="jur-country-options"><% for (ReferenceOption option : commonCountryCodes) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-currency-options"><% for (ReferenceOption option : commonCurrencyCodes) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-subgroup-options"><% for (ReferenceOption option : typeOfSubGroupOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-etr-subgroup-options"><% for (ReferenceOption option : etrTypeOfSubGroupOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-safe-options"><% for (ReferenceOption option : safeHarbourOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-deminimis-options"><% for (ReferenceOption option : deMinimisSimpleBasisOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <datalist id="jur-tin-type-options"><% for (ReferenceOption option : tinTypeOptions) { %><option value="<%= html(option.getCode()) %>"><%= html(option.getLabel()) %></option><% } %></datalist>
                        <div class="accordion-controls">
                            <button class="button button-secondary" type="button" data-open-all="jurisdiction-accordions">Tout ouvrir</button>
                            <button class="button button-secondary" type="button" data-close-all="jurisdiction-accordions">Tout replier</button>
                            <button class="button button-secondary" type="submit" name="action" value="add-jurisdiction-section">Ajouter une juridiction</button>
                        </div>
                        <div id="jurisdiction-accordions" class="accordion-stack">
                            <details class="accordion" open data-keep-open="true">
                                <summary class="accordion-summary"><span><span class="accordion-title">Sections juridiction</span><span class="accordion-subtitle"><%= html(countLabel("section", "sections", size(jurisdictionSections))) %></span></span><span><%= validationBadge(validationResult, "jurisdictionSections", !jurisdictionSections.isEmpty()) %></span></summary>
                                <div class="accordion-body">
                                    <% if (jurisdictionSections.isEmpty()) { %>
                                        <div class="empty">Aucune section juridiction n'est encore creee.</div>
                                    <% } else { for (int i = 0; i < jurisdictionSections.size(); i++) {
                                        JurisdictionSection section = jurisdictionSections.get(i);
                                        String sectionPrefix = "jurisdictionSections[" + i + "]";
                                        DocSpec docSpec = section != null ? section.getDocSpec() : null;
                                        DocSpecFormModel docSpecForm = i < jurisdictionDocSpecForms.size() ? jurisdictionDocSpecForms.get(i) : null;
                                        List<String> recJurCodes = section != null ? section.getRecipientJurisdictionCodes() : Collections.emptyList();
                                        List<JurisdictionTaxingRight> taxingRights = section != null ? section.getTaxingRights() : Collections.emptyList();
                                        GlobeTax globeTax = section != null ? section.getGlobeTax() : null;
                                        List<Etr> etrs = globeTax != null ? globeTax.getEtrs() : Collections.emptyList();
                                        InitialInternationalActivity initialActivity = globeTax != null ? globeTax.getInitialInternationalActivity() : null;
                                        SafeHarbourAndExclusion safeHarbour = section != null ? section.getSafeHarbourAndExclusion() : null;
                                        EtrComputation syntheticEtr = section != null ? section.getEtrComputation() : null;
                                        TopUpTaxComputation syntheticTopUp = section != null ? section.getTopUpTaxComputation() : null;
                                        LowTaxJurisdiction lowTax = section != null ? section.getLowTaxJurisdiction() : null;
                                        List<LowTaxConstituentEntity> lowTaxEntities = lowTax != null ? lowTax.getLowTaxConstituentEntities() : Collections.emptyList();
                                        boolean complete = section != null && section.isComplete();
                                        String topUpSummary = lowTax != null && lowTax.getTopUpTaxAmount() != null ? decimalDisplay(lowTax.getTopUpTaxAmount()) : "TopUpTaxAmount non renseigne";
                                    %>
                                        <details class="accordion accordion-nested" <%= detailsOpen(!complete) %>>
                                            <summary class="accordion-summary">
                                                <span><span class="accordion-title">Juridiction <%= i + 1 %> - <%= html(displayValue(section != null ? section.getJurisdictionCode() : null)) %> - <%= html(displayValue(section != null ? section.getLocalCurrencyCode() : null)) %> - <%= html(countLabel("destinataire", "destinataires", size(recJurCodes))) %></span><span class="accordion-subtitle"><%= html(countLabel("droit a taxer", "droits a taxer", size(taxingRights))) %> - <%= html(countLabel("ETR", "ETR", size(etrs))) %> - <%= html(topUpSummary) %></span></span>
                                                <span><%= validationBadge(validationResult, sectionPrefix, complete) %></span>
                                            </summary>
                                            <div class="accordion-actions"><button class="button button-danger" type="submit" name="action" value="remove-jurisdiction-section:<%= i %>">Supprimer</button></div>
                                            <div class="accordion-body">
                                                <%= renderDocSpecFields(docSpecForm, validationResult) %>
                                                <details class="accordion accordion-nested" open>
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Identification de la juridiction</span><span class="accordion-subtitle">RecJurCode, Jurisdiction, LocalCurrency</span></span></summary>
                                                    <div class="accordion-body"><div class="mini-grid">
                                                        <div class="field"><label>RecJurCode <span class="required">*</span></label><input name="<%= sectionPrefix %>.recipientJurisdictionCodes" value="<%= html(commaSeparated(recJurCodes)) %>" list="jur-country-options"></div>
                                                        <div class="field"><label>Jurisdiction <span class="required">*</span></label><input name="<%= sectionPrefix %>.jurisdictionCode" maxlength="2" value="<%= html(section != null ? section.getJurisdictionCode() : null) %>" list="jur-country-options"></div>
                                                        <div class="field"><label>LocalCurrency</label><input name="<%= sectionPrefix %>.localCurrencyCode" maxlength="3" value="<%= html(section != null ? section.getLocalCurrencyCode() : null) %>" list="jur-currency-options"></div>
                                                    </div></div>
                                                </details>
                                                <details class="accordion accordion-nested" <%= detailsOpen(taxingRights == null || taxingRights.isEmpty()) %>>
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Juridictions disposant d'un droit a taxer</span><span class="accordion-subtitle"><%= html(countLabel("entree", "entrees", size(taxingRights))) %></span></span><span><%= optionalBadge(taxingRights != null && !taxingRights.isEmpty()) %></span></summary>
                                                    <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-jurisdiction-taxing-right:<%= i %>">Ajouter un droit a taxer</button></div>
                                                    <div class="accordion-body">
                                                        <% if (taxingRights != null) { for (int j = 0; j < taxingRights.size(); j++) { JurisdictionTaxingRight right = taxingRights.get(j); String rightPrefix = sectionPrefix + ".taxingRights[" + j + "]"; List<JurisdictionSubgroup> subgroups = right != null ? right.getSubgroups() : Collections.emptyList(); ReportDifference difference = right != null ? right.getReportDifference() : null; %>
                                                            <details class="accordion accordion-nested" open>
                                                                <summary class="accordion-summary"><span><span class="accordion-title">Droit a taxer <%= j + 1 %> - <%= html(displayValue(right != null ? right.getJurisdictionName() : null)) %></span><span class="accordion-subtitle"><%= html(countLabel("sous-groupe", "sous-groupes", size(subgroups))) %></span></span><span><%= validationBadge(validationResult, rightPrefix, right != null && right.isComplete()) %></span></summary>
                                                                <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-jurisdiction-subgroup:<%= i %>:<%= j %>">Ajouter un sous-groupe</button><button class="button button-danger" type="submit" name="action" value="remove-jurisdiction-taxing-right:<%= i %>:<%= j %>">Supprimer</button></div>
                                                                <div class="accordion-body">
                                                                    <div class="mini-grid">
                                                                        <div class="field"><label>JurisdictionName</label><input name="<%= rightPrefix %>.jurisdictionName" maxlength="2" value="<%= html(right != null ? right.getJurisdictionName() : null) %>" list="jur-country-options"></div>
                                                                        <div class="field"><label>ETRDifference (%)</label><input type="number" step="0.0001" name="<%= rightPrefix %>.reportDifference.etrDifference" value="<%= html(percentageDisplay(difference != null ? difference.getEtrDifference() : null)) %>"></div>
                                                                        <div class="field"><label>NetGLoBEDifference</label><input type="number" step="0.01" name="<%= rightPrefix %>.reportDifference.netGlobeDifference" value="<%= html(decimalDisplay(difference != null ? difference.getNetGlobeDifference() : null)) %>"></div>
                                                                        <div class="field"><label>SBIEDifference</label><input type="number" step="0.01" name="<%= rightPrefix %>.reportDifference.sbieDifference" value="<%= html(decimalDisplay(difference != null ? difference.getSbieDifference() : null)) %>"></div>
                                                                        <div class="field"><label>AddCurrentTuTDifference</label><input type="number" step="0.01" name="<%= rightPrefix %>.reportDifference.additionalCurrentTopUpTaxDifference" value="<%= html(decimalDisplay(difference != null ? difference.getAdditionalCurrentTopUpTaxDifference() : null)) %>"></div>
                                                                        <div class="field"><label>TuTDifference</label><input type="number" step="0.01" name="<%= rightPrefix %>.reportDifference.topUpTaxDifference" value="<%= html(decimalDisplay(difference != null ? difference.getTopUpTaxDifference() : null)) %>"></div>
                                                                    </div>
                                                                    <% if (subgroups != null) { for (int k = 0; k < subgroups.size(); k++) { JurisdictionSubgroup subgroup = subgroups.get(k); Tin subgroupTin = subgroup != null ? subgroup.getTin() : null; String subgroupPrefix = rightPrefix + ".subgroups[" + k + "]"; %>
                                                                        <div class="field-grid">
                                                                            <div class="field"><label>Subgroup TIN</label><input name="<%= subgroupPrefix %>.tin.value" value="<%= html(tinValue(subgroupTin)) %>"></div>
                                                                            <div class="field"><label>TIN issuedBy</label><input name="<%= subgroupPrefix %>.tin.issuedBy" value="<%= html(tinIssuedBy(subgroupTin)) %>" list="jur-country-options"></div>
                                                                            <div class="field"><label>TypeOfTIN</label><input name="<%= subgroupPrefix %>.tin.typeOfTin" value="<%= html(tinType(subgroupTin)) %>" list="jur-tin-type-options"></div>
                                                                            <div class="field"><label>TypeofSubGroup</label><input name="<%= subgroupPrefix %>.typeOfSubGroups" value="<%= html(commaSeparated(subgroup != null ? subgroup.getTypeOfSubGroups() : null)) %>" list="jur-subgroup-options"></div>
                                                                            <div class="field"><label>&nbsp;</label><button class="button button-danger" type="submit" name="action" value="remove-jurisdiction-subgroup:<%= i %>:<%= j %>:<%= k %>">Supprimer le sous-groupe</button></div>
                                                                        </div>
                                                                    <% } } %>
                                                                </div>
                                                            </details>
                                                        <% } } %>
                                                    </div>
                                                </details>
                                                <details class="accordion accordion-nested" <%= detailsOpen(etrs == null || etrs.isEmpty()) %>>
                                                    <summary class="accordion-summary"><span><span class="accordion-title">GLoBETax</span><span class="accordion-subtitle"><%= html(countLabel("ETR", "ETR", size(etrs))) %> et InitialInternationalActivity</span></span><span><%= validationBadge(validationResult, sectionPrefix + ".globeTax", globeTax != null) %></span></summary>
                                                    <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-etr:<%= i %>">Ajouter une ETR</button></div>
                                                    <div class="accordion-body">
                                                        <% if (etrs == null || etrs.isEmpty()) { %><div class="note">Le bloc GLoBETax est cree meme sans ETR detaillee.</div><% } else { for (int j = 0; j < etrs.size(); j++) { Etr etr = etrs.get(j); String etrPrefix = sectionPrefix + ".globeTax.etrs[" + j + "]"; JurisdictionSubgroup etrSubgroup = etr != null ? etr.getSubgroup() : null; Tin etrTin = etrSubgroup != null ? etrSubgroup.getTin() : null; EtrStatus status = etr != null ? etr.getEtrStatus() : null; EtrException exception = status != null ? status.getEtrException() : null; DeMinimisSimplifiedNmceCalculation deMinimis = exception != null ? exception.getDeMinimisSimplifiedNmceCalculation() : null; TransitionalCbcrSafeHarbour cbcr = exception != null ? exception.getTransitionalCbcrSafeHarbour() : null; UtprSafeHarbour etrUtpr = exception != null ? exception.getUtprSafeHarbour() : null; EtrComputation etrComputation = status != null ? status.getEtrComputation() : null; EtrElection election = etr != null ? etr.getElection() : null; %>
                                                            <details class="accordion accordion-nested" open>
                                                                <summary class="accordion-summary"><span><span class="accordion-title">ETR <%= j + 1 %> - <%= html(tinSummary(etrTin)) %></span><span class="accordion-subtitle"><%= html(commaSeparated(etrSubgroup != null ? etrSubgroup.getTypeOfSubGroups() : null)) %></span></span></summary>
                                                                <div class="accordion-actions"><button class="button button-danger" type="submit" name="action" value="remove-etr:<%= i %>:<%= j %>">Supprimer</button></div>
                                                                <div class="accordion-body"><div class="mini-grid">
                                                                    <div class="field"><label>SubGroup TIN</label><input name="<%= etrPrefix %>.subgroup.tin.value" value="<%= html(tinValue(etrTin)) %>"></div>
                                                                    <div class="field"><label>ETR TypeofSubGroup</label><input name="<%= etrPrefix %>.subgroup.typeOfSubGroups" value="<%= html(commaSeparated(etrSubgroup != null ? etrSubgroup.getTypeOfSubGroups() : null)) %>" list="jur-etr-subgroup-options"></div>
                                                                    <div class="field"><label>Deminimis Basis</label><input name="<%= etrPrefix %>.etrStatus.etrException.deMinimisSimplifiedNmceCalculation.basis" value="<%= html(deMinimis != null ? deMinimis.getBasis() : null) %>" list="jur-deminimis-options"></div>
                                                                    <div class="field"><label>TransitionalCbCR Revenue</label><input type="number" step="0.01" name="<%= etrPrefix %>.etrStatus.etrException.transitionalCbcrSafeHarbour.revenue" value="<%= html(decimalDisplay(cbcr != null ? cbcr.getRevenue() : null)) %>"></div>
                                                                    <div class="field"><label>TransitionalCbCR Profit</label><input type="number" step="0.01" name="<%= etrPrefix %>.etrStatus.etrException.transitionalCbcrSafeHarbour.profit" value="<%= html(decimalDisplay(cbcr != null ? cbcr.getProfit() : null)) %>"></div>
                                                                    <div class="field"><label>UTPRSafeHarbour CITRate (%)</label><input type="number" step="0.0001" name="<%= etrPrefix %>.etrStatus.etrException.utprSafeHarbour.citRate" value="<%= html(percentageDisplay(etrUtpr != null ? etrUtpr.getCitRate() : null)) %>"></div>
                                                                    <div class="field"><label>ETR FANIL</label><input type="number" step="0.01" name="<%= etrPrefix %>.etrStatus.etrComputation.financialAccountingNetIncomeOrLoss" value="<%= html(decimalDisplay(etrComputation != null ? etrComputation.getFinancialAccountingNetIncomeOrLoss() : null)) %>"></div>
                                                                    <div class="field"><label>ETR NetGloBEIncome</label><input type="number" step="0.01" name="<%= etrPrefix %>.etrStatus.etrComputation.globeIncomeOrLoss" value="<%= html(decimalDisplay(etrComputation != null ? etrComputation.getGlobeIncomeOrLoss() : null)) %>"></div>
                                                                    <div class="field"><label>ETR EffectiveTaxRate (%)</label><input type="number" step="0.0001" name="<%= etrPrefix %>.etrStatus.etrComputation.effectiveTaxRate" value="<%= html(percentageDisplay(etrComputation != null ? etrComputation.getEffectiveTaxRate() : null)) %>"></div>
                                                                    <div class="field"><label>SimplifiedReporting</label><select name="<%= etrPrefix %>.election.simplifiedReporting"><option value="">Non renseigne</option><option value="true" <%= selected(election != null ? election.getSimplifiedReporting() : null, true) %>>Oui</option><option value="false" <%= selected(election != null ? election.getSimplifiedReporting() : null, false) %>>Non</option></select></div>
                                                                    <div class="field field-full"><label>Election synthetique / TODO XSD</label><textarea name="<%= etrPrefix %>.election.electionDetails"><%= html(election != null ? election.getElectionDetails() : null) %></textarea></div>
                                                                </div></div>
                                                            </details>
                                                        <% } } %>
                                                        <details class="accordion accordion-nested">
                                                            <summary class="accordion-summary"><span><span class="accordion-title">InitialInternationalActivity</span><span class="accordion-subtitle">Bloc optionnel</span></span><span><%= optionalBadge(initialActivity != null && initialActivity.hasAnyValue()) %></span></summary>
                                                            <div class="accordion-body"><div class="mini-grid">
                                                                <div class="field"><label>StartDate</label><input type="date" name="<%= sectionPrefix %>.globeTax.initialInternationalActivity.startDate" value="<%= html(dateValue(initialActivity != null ? initialActivity.getStartDate() : null)) %>"></div>
                                                                <div class="field"><label>ReferenceJurisdictionCode</label><input name="<%= sectionPrefix %>.globeTax.initialInternationalActivity.referenceJurisdictionCode" value="<%= html(initialActivity != null ? initialActivity.getReferenceJurisdictionCode() : null) %>" list="jur-country-options"></div>
                                                                <div class="field"><label>ReferenceTangibleAssetValue</label><input type="number" step="0.01" name="<%= sectionPrefix %>.globeTax.initialInternationalActivity.referenceTangibleAssetValue" value="<%= html(decimalDisplay(initialActivity != null ? initialActivity.getReferenceTangibleAssetValue() : null)) %>"></div>
                                                                <div class="field"><label>NumberOfJurisdictions</label><input type="number" step="1" name="<%= sectionPrefix %>.globeTax.initialInternationalActivity.numberOfJurisdictions" value="<%= html(initialActivity != null ? initialActivity.getNumberOfJurisdictions() : null) %>"></div>
                                                                <div class="field"><label>SumTangibleAssetValue</label><input type="number" step="0.01" name="<%= sectionPrefix %>.globeTax.initialInternationalActivity.sumTangibleAssetValue" value="<%= html(decimalDisplay(initialActivity != null ? initialActivity.getSumTangibleAssetValue() : null)) %>"></div>
                                                                <div class="note field-full">TODO : ajouter un repeater pour OtherJurisdictions.</div>
                                                            </div></div>
                                                        </details>
                                                    </div>
                                                </details>
                                                <details class="accordion accordion-nested">
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Regimes de protection et calculs synthetiques</span><span class="accordion-subtitle">Safe harbour, ETR et top-up tax facade</span></span><span><%= optionalBadge(safeHarbour != null || syntheticEtr != null || syntheticTopUp != null) %></span></summary>
                                                    <div class="accordion-body"><div class="mini-grid">
                                                        <div class="field"><label>SafeHarbour</label><input name="<%= sectionPrefix %>.safeHarbourAndExclusion.selectedSafeHarbour" value="<%= html(safeHarbour != null ? safeHarbour.getSelectedSafeHarbour() : null) %>" list="jur-safe-options"></div>
                                                        <div class="field"><label>DeMinimisElection</label><select name="<%= sectionPrefix %>.safeHarbourAndExclusion.deMinimisElection"><option value="">Non renseigne</option><option value="true" <%= selected(safeHarbour != null ? safeHarbour.getDeMinimisElection() : null, true) %>>Oui</option><option value="false" <%= selected(safeHarbour != null ? safeHarbour.getDeMinimisElection() : null, false) %>>Non</option></select></div>
                                                        <div class="field"><label>TransitionalCbCRSafeHarbour</label><select name="<%= sectionPrefix %>.safeHarbourAndExclusion.transitionalCbcrSafeHarbour"><option value="">Non renseigne</option><option value="true" <%= selected(safeHarbour != null ? safeHarbour.getTransitionalCbcrSafeHarbour() : null, true) %>>Oui</option><option value="false" <%= selected(safeHarbour != null ? safeHarbour.getTransitionalCbcrSafeHarbour() : null, false) %>>Non</option></select></div>
                                                        <div class="field"><label>FANIL total</label><input type="number" step="0.01" name="<%= sectionPrefix %>.etrComputation.financialAccountingNetIncomeOrLoss" value="<%= html(decimalDisplay(syntheticEtr != null ? syntheticEtr.getFinancialAccountingNetIncomeOrLoss() : null)) %>"></div>
                                                        <div class="field"><label>NetGloBEIncome total</label><input type="number" step="0.01" name="<%= sectionPrefix %>.etrComputation.globeIncomeOrLoss" value="<%= html(decimalDisplay(syntheticEtr != null ? syntheticEtr.getGlobeIncomeOrLoss() : null)) %>"></div>
                                                        <div class="field"><label>AdjustedCoveredTax total</label><input type="number" step="0.01" name="<%= sectionPrefix %>.etrComputation.adjustedCoveredTaxes" value="<%= html(decimalDisplay(syntheticEtr != null ? syntheticEtr.getAdjustedCoveredTaxes() : null)) %>"></div>
                                                        <div class="field"><label>EffectiveTaxRate (%)</label><input type="number" step="0.0001" name="<%= sectionPrefix %>.etrComputation.effectiveTaxRate" value="<%= html(percentageDisplay(syntheticEtr != null ? syntheticEtr.getEffectiveTaxRate() : null)) %>"></div>
                                                        <div class="field"><label>SBIE</label><input type="number" step="0.01" name="<%= sectionPrefix %>.etrComputation.substanceBasedIncomeExclusion" value="<%= html(decimalDisplay(syntheticEtr != null ? syntheticEtr.getSubstanceBasedIncomeExclusion() : null)) %>"></div>
                                                        <div class="field"><label>AdditionalTopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.etrComputation.additionalTopUpTax" value="<%= html(decimalDisplay(syntheticEtr != null ? syntheticEtr.getAdditionalTopUpTax() : null)) %>"></div>
                                                        <div class="field"><label>QDMTT TopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.topUpTaxComputation.qdmttTopUpTax" value="<%= html(decimalDisplay(syntheticTopUp != null ? syntheticTopUp.getQdmttTopUpTax() : null)) %>"></div>
                                                        <div class="field"><label>GLoBE TopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.topUpTaxComputation.globeTopUpTax" value="<%= html(decimalDisplay(syntheticTopUp != null ? syntheticTopUp.getGlobeTopUpTax() : null)) %>"></div>
                                                        <div class="field"><label>Domestic TopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.topUpTaxComputation.domesticTopUpTax" value="<%= html(decimalDisplay(syntheticTopUp != null ? syntheticTopUp.getDomesticTopUpTax() : null)) %>"></div>
                                                    </div></div>
                                                </details>
                                                <details class="accordion accordion-nested" <%= detailsOpen(lowTax != null && lowTax.hasAnyValue()) %>>
                                                    <summary class="accordion-summary"><span><span class="accordion-title">LowTaxJurisdiction / Impot complementaire</span><span class="accordion-subtitle"><%= html(countLabel("LTCE", "LTCE", size(lowTaxEntities))) %></span></span><span><%= lowTax != null && lowTax.hasAnyValue() ? validationBadge(validationResult, sectionPrefix + ".lowTaxJurisdiction", lowTax.getTopUpTaxAmount() != null) : optionalBadge(false) %></span></summary>
                                                    <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-low-tax-ce:<%= i %>">Ajouter une LTCE</button></div>
                                                    <div class="accordion-body">
                                                        <div class="mini-grid">
                                                            <div class="field"><label>TopUpTaxAmount</label><input type="number" step="0.01" name="<%= sectionPrefix %>.lowTaxJurisdiction.topUpTaxAmount" value="<%= html(decimalDisplay(lowTax != null ? lowTax.getTopUpTaxAmount() : null)) %>"></div>
                                                        </div>
                                                        <% if (lowTaxEntities != null) { for (int j = 0; j < lowTaxEntities.size(); j++) { LowTaxConstituentEntity entity = lowTaxEntities.get(j); String ltcePrefix = sectionPrefix + ".lowTaxJurisdiction.lowTaxConstituentEntities[" + j + "]"; Tin ltceTin = entity != null ? entity.getTin() : null; List<IirAllocation> iirs = entity != null ? entity.getIirAllocations() : Collections.emptyList(); %>
                                                            <details class="accordion accordion-nested" open>
                                                                <summary class="accordion-summary"><span><span class="accordion-title">LTCE <%= j + 1 %> - <%= html(tinSummary(ltceTin)) %></span><span class="accordion-subtitle"><%= html(countLabel("IIR", "IIR", size(iirs))) %></span></span></summary>
                                                                <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-iir-allocation:<%= i %>:<%= j %>">Ajouter une IIR</button><button class="button button-danger" type="submit" name="action" value="remove-low-tax-ce:<%= i %>:<%= j %>">Supprimer</button></div>
                                                                <div class="accordion-body">
                                                                    <div class="mini-grid">
                                                                        <div class="field"><label>TIN</label><input name="<%= ltcePrefix %>.tin.value" value="<%= html(tinValue(ltceTin)) %>"></div>
                                                                        <div class="field"><label>TIN issuedBy</label><input name="<%= ltcePrefix %>.tin.issuedBy" value="<%= html(tinIssuedBy(ltceTin)) %>" list="jur-country-options"></div>
                                                                        <div class="field"><label>TypeOfTIN</label><input name="<%= ltcePrefix %>.tin.typeOfTin" value="<%= html(tinType(ltceTin)) %>" list="jur-tin-type-options"></div>
                                                                    </div>
                                                                    <% if (iirs != null) { for (int k = 0; k < iirs.size(); k++) { IirAllocation iir = iirs.get(k); String iirPrefix = ltcePrefix + ".iirAllocations[" + k + "]"; List<ParentEntityAllocation> parents = iir != null ? iir.getParentEntities() : Collections.emptyList(); %>
                                                                        <details class="accordion accordion-nested" open>
                                                                            <summary class="accordion-summary"><span><span class="accordion-title">IIR <%= k + 1 %></span><span class="accordion-subtitle">TopUpTax <%= html(decimalDisplay(iir != null ? iir.getTopUpTax() : null)) %></span></span></summary>
                                                                            <div class="accordion-actions"><button class="button button-secondary" type="submit" name="action" value="add-parent-entity-allocation:<%= i %>:<%= j %>:<%= k %>">Ajouter ParentEntity</button><button class="button button-danger" type="submit" name="action" value="remove-iir-allocation:<%= i %>:<%= j %>:<%= k %>">Supprimer</button></div>
                                                                            <div class="accordion-body">
                                                                                <div class="mini-grid">
                                                                                    <div class="field"><label>NetGlobeIncome</label><input type="number" step="0.01" name="<%= iirPrefix %>.netGlobeIncome" value="<%= html(decimalDisplay(iir != null ? iir.getNetGlobeIncome() : null)) %>"></div>
                                                                                    <div class="field"><label>TopUpTax</label><input type="number" step="0.01" name="<%= iirPrefix %>.topUpTax" value="<%= html(decimalDisplay(iir != null ? iir.getTopUpTax() : null)) %>"></div>
                                                                                </div>
                                                                                <% if (parents != null) { for (int l = 0; l < parents.size(); l++) { ParentEntityAllocation parent = parents.get(l); String parentPrefix = iirPrefix + ".parentEntities[" + l + "]"; Tin parentTin = parent != null ? parent.getTin() : null; %>
                                                                                    <div class="field-grid">
                                                                                        <div class="field"><label>Parent TIN</label><input name="<%= parentPrefix %>.tin.value" value="<%= html(tinValue(parentTin)) %>"></div>
                                                                                        <div class="field"><label>ResCountryCode</label><input name="<%= parentPrefix %>.residenceCountryCode" value="<%= html(parent != null ? parent.getResidenceCountryCode() : null) %>" list="jur-country-options"></div>
                                                                                        <div class="field"><label>InclusionRatio (%)</label><input type="number" step="0.0001" name="<%= parentPrefix %>.inclusionRatio" value="<%= html(percentageDisplay(parent != null ? parent.getInclusionRatio() : null)) %>"></div>
                                                                                        <div class="field"><label>OtherOwnershipAllocation</label><input type="number" step="0.01" name="<%= parentPrefix %>.otherOwnershipAllocation" value="<%= html(decimalDisplay(parent != null ? parent.getOtherOwnershipAllocation() : null)) %>"></div>
                                                                                        <div class="field"><label>TopUpTaxShare</label><input type="number" step="0.01" name="<%= parentPrefix %>.topUpTaxShare" value="<%= html(decimalDisplay(parent != null ? parent.getTopUpTaxShare() : null)) %>"></div>
                                                                                        <div class="field"><label>IIROffSet</label><input type="number" step="0.01" name="<%= parentPrefix %>.iirOffset" value="<%= html(decimalDisplay(parent != null ? parent.getIirOffset() : null)) %>"></div>
                                                                                        <div class="field"><label>TopUpTax</label><input type="number" step="0.01" name="<%= parentPrefix %>.topUpTax" value="<%= html(decimalDisplay(parent != null ? parent.getTopUpTax() : null)) %>"></div>
                                                                                        <div class="field"><label>&nbsp;</label><button class="button button-danger" type="submit" name="action" value="remove-parent-entity-allocation:<%= i %>:<%= j %>:<%= k %>:<%= l %>">Supprimer</button></div>
                                                                                    </div>
                                                                                <% } } %>
                                                                            </div>
                                                                        </details>
                                                                    <% } } %>
                                                                </div>
                                                            </details>
                                                        <% } } %>
                                                        <% UtprJurisdiction utpr = lowTax != null ? lowTax.getUtpr() : null; %>
                                                        <details class="accordion accordion-nested">
                                                            <summary class="accordion-summary"><span><span class="accordion-title">UTPR</span><span class="accordion-subtitle"><%= html(displayValue(utpr != null ? utpr.getMode() : null)) %></span></span><span><%= optionalBadge(utpr != null && utpr.hasAnyValue()) %></span></summary>
                                                            <div class="accordion-body"><div class="mini-grid">
                                                                <div class="field"><label>Mode</label><select name="<%= sectionPrefix %>.lowTaxJurisdiction.utpr.mode"><option value="">Non renseigne</option><option value="SAFE_HARBOUR" <%= selected(utpr != null ? utpr.getMode() : null, "SAFE_HARBOUR") %>>SAFE_HARBOUR</option><option value="CALCULATION" <%= selected(utpr != null ? utpr.getMode() : null, "CALCULATION") %>>CALCULATION</option></select></div>
                                                                <div class="field"><label>CITRate (%)</label><input type="number" step="0.0001" name="<%= sectionPrefix %>.lowTaxJurisdiction.utpr.citRate" value="<%= html(percentageDisplay(utpr != null ? utpr.getCitRate() : null)) %>"></div>
                                                                <div class="field"><label>TotalUTPRTopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.lowTaxJurisdiction.utpr.totalUtprTopUpTax" value="<%= html(decimalDisplay(utpr != null ? utpr.getTotalUtprTopUpTax() : null)) %>"></div>
                                                                <div class="field"><label>Article2.5.1TopUpTax</label><input type="number" step="0.01" name="<%= sectionPrefix %>.lowTaxJurisdiction.utpr.article251TopUpTax" value="<%= html(decimalDisplay(utpr != null ? utpr.getArticle251TopUpTax() : null)) %>"></div>
                                                            </div></div>
                                                        </details>
                                                    </div>
                                                </details>
                                                <details class="accordion accordion-nested">
                                                    <summary class="accordion-summary"><span><span class="accordion-title">Informations additionnelles</span><span class="accordion-subtitle">AdditionalInfo et TODO AdditionalDataPoint</span></span><span><%= section != null && hasText(section.getAdditionalInfo()) ? completionBadge(true) : optionalBadge(false) %></span></summary>
                                                    <div class="accordion-body"><div class="field"><label>AdditionalInfo</label><textarea name="<%= sectionPrefix %>.additionalInfo"><%= html(section != null ? section.getAdditionalInfo() : null) %></textarea></div><div class="note">TODO : brancher un composant AdditionalDataPoint reutilisable.</div></div>
                                                </details>
                                            </div>
                                        </details>
                                    <% } } %>
                                </div>
                            </details>
                        </div>
                        <div class="form-actions"><button class="button button-primary" type="submit" name="action" value="save-step">Enregistrer ce bloc</button></div>
                    </form>
                <% } else if (currentStep == GlobeWorkflowStep.UTPR_ATTRIBUTION) { %>
                    <div class="field-grid">
                        <div class="field-item"><strong>Attribution RBII / UTPR</strong><br><span class="muted">Le formulaire detaille sera ajoute dans une prochaine iteration.</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.REVIEW) { %>
                    <div class="stats">
                        <div class="field-item"><strong><%= summaryCount %></strong><br><span class="muted">Syntheses</span></div>
                        <div class="field-item"><strong><%= jurisdictionCount %></strong><br><span class="muted">Sections juridiction</span></div>
                        <div class="field-item"><strong><%= utprCount %></strong><br><span class="muted">Blocs UTPR</span></div>
                    </div>
                <% } else if (currentStep == GlobeWorkflowStep.EXPORT) { %>
                    <div class="field-grid"><div class="field-item"><strong>Export XML</strong><br><span class="muted">La generation du fichier XML sera disponible ulterieurement.</span></div></div>
                <% } %>

                <div class="step-actions" style="margin-top:18px;">
                    <form action="<%= html(appAction) %>" method="post">
                        <input type="hidden" name="action" value="previous">
                        <input type="hidden" name="step" value="<%= html(currentStep.getCode()) %>">
                        <button class="button button-secondary" type="submit" <%= canGoPrevious ? "" : "disabled" %>>Precedent</button>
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

            <section class="messages-panel">
                <h2>Messages de validation</h2>
                <% if (validationResult == null || !validationResult.hasMessages()) { %>
                    <div class="empty">Aucun message de validation pour le bloc courant.</div>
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
    document.querySelectorAll('[data-open-all]').forEach((button) => {
        button.addEventListener('click', () => {
            const root = document.getElementById(button.dataset.openAll);
            if (root) root.querySelectorAll('details').forEach((item) => { item.open = true; });
        });
    });
    document.querySelectorAll('[data-close-all]').forEach((button) => {
        button.addEventListener('click', () => {
            const root = document.getElementById(button.dataset.closeAll);
            if (root) root.querySelectorAll('details').forEach((item) => { item.open = item.dataset.keepOpen === 'true'; });
        });
    });
})();
</script>
</body>
</html>
