package fr.openglobexml.service.form;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Lit les parametres HTTP et met a jour le brouillon conserve en session.
 */
public class FormBindingService {

    public BindingResult bindStep(HttpServletRequest request, GlobeReturn draft, GlobeWorkflowStep step) {
        if (draft == null) {
            BindingResult result = new BindingResult();
            result.addMessage("WARNING - Aucun brouillon n'est disponible pour enregistrer les donnees.");
            return result;
        }
        if (step == null) {
            BindingResult result = new BindingResult();
            result.addMessage("WARNING - Aucune etape courante n'a ete identifiee.");
            return result;
        }

        return switch (step) {
            case MESSAGE_SPEC -> bindMessageSpec(request, draft);
            case FILING_INFO -> bindFilingInfo(request, draft);
            case GENERAL_SECTION -> bindGeneralSection(request, draft);
            case SUMMARY -> bindSummary(request, draft);
            case JURISDICTION_SECTION -> bindJurisdictionSection(request, draft);
            case UTPR_ATTRIBUTION -> bindUtprAttribution(request, draft);
            default -> bindNonEditableStep(step);
        };
    }

    public BindingResult bindMessageSpec(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        MessageSpec messageSpec = ensureMessageSpec(draft);
        if (messageSpec == null) {
            result.addMessage("WARNING - Le bloc MessageSpec n'a pas pu etre cree.");
            return result;
        }

        bindString(request, result, messageSpec::setSendingEntityIn,
                "messageSpec.sendingEntityIn", "sendingEntityIn");
        bindString(request, result, messageSpec::setTransmittingCountry, FormValueParser::cleanCode,
                "messageSpec.transmittingCountry", "transmittingCountry");
        bindString(request, result, messageSpec::setReceivingCountry, FormValueParser::cleanCode,
                "messageSpec.receivingCountry", "receivingCountry");
        bindString(request, result, messageSpec::setMessageType, FormValueParser::cleanUpper,
                "messageSpec.messageType", "messageType");
        // Les tirets et underscores restent visibles pour que la validation pedagogique les signale.
        bindString(request, result, messageSpec::setMessageRefId, FormValueParser::cleanIdentifier,
                "messageSpec.messageRefId", "messageRefId");
        bindString(request, result, messageSpec::setMessageTypeIndic, FormValueParser::cleanCode,
                "messageSpec.messageTypeIndic", "messageTypeIndic");
        bindLocalDate(request, result, messageSpec::setReportingPeriod,
                "messageSpec.reportingPeriod", "reportingPeriod");
        bindLocalDateTime(request, result, messageSpec::setTimestamp,
                "messageSpec.timestamp", "timestamp");
        bindString(request, result, messageSpec::setContact, FormValueParser::clean,
                "messageSpec.contact", "contact");
        bindString(request, result, messageSpec::setWarning, FormValueParser::clean,
                "messageSpec.warning", "warning");

        return result;
    }

    public BindingResult bindFilingInfo(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        FilingInfo filingInfo = ensureFilingInfo(draft);
        if (filingInfo == null) {
            result.addMessage("WARNING - Le bloc FilingInfo n'a pas pu etre cree.");
            return result;
        }

        FilingEntity filingEntity = ensureFilingEntity(filingInfo);
        AccountingInfo accountingInfo = ensureAccountingInfo(filingInfo);
        ReportingPeriod period = ensureReportingPeriod(filingInfo);
        DocSpec docSpec = ensureFilingDocSpec(filingInfo);

        bindString(request, result, filingEntity::setName, FormValueParser::clean,
                "filingInfo.filingEntity.name", "filingEntityName");
        bindString(request, result, filingEntity::setTin, FormValueParser::cleanIdentifier,
                "filingInfo.filingEntity.tin", "filingEntityTin");
        bindStringWithFreeValue(request, result, filingEntity::setTinIssuedBy, FormValueParser::cleanCode,
                "filingInfo.filingEntity.tinIssuedBy", "filingInfo.filingEntity.tinIssuedByFree",
                "filingEntityTinIssuedBy");
        bindString(request, result, filingEntity::setTinType, FormValueParser::cleanCode,
                "filingInfo.filingEntity.tinType", "filingEntityTinType");
        bindStringWithFreeValue(request, result, filingEntity::setResidenceCountryCode, FormValueParser::cleanCode,
                "filingInfo.filingEntity.residenceCountryCode",
                "filingInfo.filingEntity.residenceCountryCodeFree",
                "filingEntityResidenceCountryCode");
        bindString(request, result, filingEntity::setRole, FormValueParser::cleanCode,
                "filingInfo.filingEntity.role", "filingEntityRole");

        bindString(request, result, filingInfo::setMneGroupName,
                "filingInfo.mneGroupName", "mneGroupName");
        bindString(request, result, filingInfo::setAdditionalInfo,
                "filingInfo.additionalInfo", "additionalInfo");

        bindString(request, result, accountingInfo::setConsolidatedFinancialStatementType, FormValueParser::cleanCode,
                "filingInfo.accountingInfo.consolidatedFinancialStatementType",
                "consolidatedFinancialStatementType");
        bindString(request, result, accountingInfo::setFinancialAccountingStandard,
                "filingInfo.accountingInfo.financialAccountingStandard", "financialAccountingStandard");
        bindStringWithFreeValue(request, result, accountingInfo::setCurrencyCode, FormValueParser::cleanCode,
                "filingInfo.accountingInfo.currencyCode",
                "filingInfo.accountingInfo.currencyCodeFree",
                "currencyCode");

        bindLocalDate(request, result, period::setStartDate,
                "filingInfo.period.startDate", "periodStartDate");
        bindLocalDate(request, result, period::setEndDate,
                "filingInfo.period.endDate", "periodEndDate");

        bindString(request, result, docSpec::setDocTypeIndic, FormValueParser::cleanCode,
                "filingInfo.docSpec.docTypeIndic", "docTypeIndic");
        bindString(request, result, docSpec::setDocRefId, FormValueParser::cleanIdentifier,
                "filingInfo.docSpec.docRefId", "docRefId");
        bindString(request, result, docSpec::setCorrDocRefId, FormValueParser::cleanIdentifier,
                "filingInfo.docSpec.corrDocRefId", "corrDocRefId");

        return result;
    }

    public BindingResult bindGeneralSection(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        GeneralSection generalSection = ensureGeneralSection(draft);
        if (generalSection == null) {
            result.addMessage("WARNING - Le bloc GeneralSection n'a pas pu etre cree.");
            return result;
        }

        DocSpec docSpec = ensureGeneralDocSpec(generalSection);
        bindString(request, result, docSpec::setDocTypeIndic,
                "generalSection.docSpec.docTypeIndic", "docTypeIndic");
        bindString(request, result, docSpec::setDocRefId,
                "generalSection.docSpec.docRefId", "docRefId");
        bindString(request, result, docSpec::setCorrDocRefId,
                "generalSection.docSpec.corrDocRefId", "corrDocRefId");
        bindCountryCodeList(request, result, generalSection::setRecipientJurisdictionCodes,
                "generalSection.recipientJurisdictionCodes", "recipientJurisdictionCodes");
        bindBoolean(request, result, generalSection::setUnreportedChangesInCorporateStructure,
                "generalSection.unreportedChangesInCorporateStructure",
                "unreportedChangesInCorporateStructure");
        bindString(request, result, generalSection::setAdditionalInfo,
                "generalSection.additionalInfo", "additionalInfo");

        // TODO Gerer les UPE, CE, entites exclues et changements de structure dans une prochaine etape.
        return result;
    }

    public BindingResult bindSummary(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        result.addMessage("INFO - Le binding detaille des syntheses sera ajoute dans une prochaine etape.");
        return result;
    }

    public BindingResult bindJurisdictionSection(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        result.addMessage("INFO - Le binding detaille des sections juridiction sera ajoute dans une prochaine etape.");
        return result;
    }

    public BindingResult bindUtprAttribution(HttpServletRequest request, GlobeReturn draft) {
        BindingResult result = new BindingResult();
        result.addMessage("INFO - Le binding detaille de l'attribution UTPR sera ajoute dans une prochaine etape.");
        return result;
    }

    private BindingResult bindNonEditableStep(GlobeWorkflowStep step) {
        BindingResult result = new BindingResult();
        result.addMessage("INFO - L'etape " + step.getLabel() + " ne contient pas encore de formulaire detaille.");
        return result;
    }

    private MessageSpec ensureMessageSpec(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getMessageSpec() == null) {
            draft.setMessageSpec(new MessageSpec());
        }
        return draft.getMessageSpec();
    }

    private FilingInfo ensureFilingInfo(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getFilingInfo() == null) {
            draft.setFilingInfo(new FilingInfo());
        }
        return draft.getFilingInfo();
    }

    private FilingEntity ensureFilingEntity(FilingInfo filingInfo) {
        if (filingInfo.getFilingEntity() == null) {
            filingInfo.setFilingEntity(new FilingEntity());
        }
        return filingInfo.getFilingEntity();
    }

    private AccountingInfo ensureAccountingInfo(FilingInfo filingInfo) {
        if (filingInfo.getAccountingInfo() == null) {
            filingInfo.setAccountingInfo(new AccountingInfo());
        }
        return filingInfo.getAccountingInfo();
    }

    private ReportingPeriod ensureReportingPeriod(FilingInfo filingInfo) {
        if (filingInfo.getPeriod() == null) {
            filingInfo.setPeriod(new ReportingPeriod());
        }
        return filingInfo.getPeriod();
    }

    private DocSpec ensureFilingDocSpec(FilingInfo filingInfo) {
        if (filingInfo.getDocSpec() == null) {
            filingInfo.setDocSpec(new DocSpec());
        }
        return filingInfo.getDocSpec();
    }

    private GeneralSection ensureGeneralSection(GlobeReturn draft) {
        if (draft == null) {
            return null;
        }
        if (draft.getGeneralSection() == null) {
            draft.setGeneralSection(new GeneralSection());
        }
        return draft.getGeneralSection();
    }

    private DocSpec ensureGeneralDocSpec(GeneralSection generalSection) {
        if (generalSection.getDocSpec() == null) {
            generalSection.setDocSpec(new DocSpec());
        }
        return generalSection.getDocSpec();
    }

    private void bindString(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            String... parameterNames) {
        bindString(request, result, setter, FormValueParser::clean, parameterNames);
    }

    private void bindString(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            Function<String, String> cleaner,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(cleaner.apply(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindStringWithFreeValue(
            HttpServletRequest request,
            BindingResult result,
            Consumer<String> setter,
            Function<String, String> cleaner,
            String selectedParameterName,
            String freeParameterName,
            String... legacyParameterNames) {
        boolean hasSelectedParameter = hasParameter(request, selectedParameterName);
        boolean hasFreeParameter = hasParameter(request, freeParameterName);
        boolean hasLegacyParameter = hasParameter(request, legacyParameterNames);
        if (!hasSelectedParameter && !hasFreeParameter && !hasLegacyParameter) {
            return;
        }

        String freeValue = hasFreeParameter ? FormValueParser.clean(getParameter(request, freeParameterName)) : null;
        String rawValue = freeValue != null
                ? getParameter(request, freeParameterName)
                : getParameter(request, selectedParameterName);
        if (rawValue == null) {
            rawValue = getParameter(request, legacyParameterNames);
        }
        setter.accept(cleaner.apply(rawValue));
        result.markChanged();
    }

    private void bindLocalDate(
            HttpServletRequest request,
            BindingResult result,
            Consumer<LocalDate> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseLocalDate(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindLocalDateTime(
            HttpServletRequest request,
            BindingResult result,
            Consumer<LocalDateTime> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseLocalDateTime(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindBoolean(
            HttpServletRequest request,
            BindingResult result,
            Consumer<Boolean> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        setter.accept(FormValueParser.parseBoolean(getParameter(request, parameterNames)));
        result.markChanged();
    }

    private void bindCountryCodeList(
            HttpServletRequest request,
            BindingResult result,
            Consumer<List<String>> setter,
            String... parameterNames) {
        if (!hasParameter(request, parameterNames)) {
            return;
        }
        List<String> values = FormValueParser.parseStringList(getParameterValues(request, parameterNames));
        setter.accept(toUpperCaseValues(values));
        result.markChanged();
    }

    private List<String> toUpperCaseValues(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            String cleanValue = FormValueParser.clean(value);
            if (cleanValue != null) {
                result.add(cleanValue.toUpperCase(Locale.ROOT));
            }
        }
        return result;
    }

    private boolean hasParameter(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return false;
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                return true;
            }
        }
        return false;
    }

    private String getParameter(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return null;
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                return request.getParameter(parameterName);
            }
        }
        return null;
    }

    private String[] getParameterValues(HttpServletRequest request, String... parameterNames) {
        if (request == null || parameterNames == null) {
            return new String[0];
        }
        Map<String, String[]> parameterMap = request.getParameterMap();
        for (String parameterName : parameterNames) {
            if (parameterMap.containsKey(parameterName)) {
                String[] values = request.getParameterValues(parameterName);
                return values != null ? values : new String[0];
            }
        }
        return new String[0];
    }
}
