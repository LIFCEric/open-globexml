package fr.openglobexml.service.form;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.OwnershipChange;
import fr.openglobexml.model.PreOwnership;
import fr.openglobexml.model.Qiir;
import fr.openglobexml.model.QiirException;
import fr.openglobexml.model.Qutpr;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.Upe;
import fr.openglobexml.service.workflow.GlobeWorkflowStep;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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

        generalSection.setUltimateParentEntities(bindUltimateParentEntities(request));
        generalSection.setConstituentEntities(bindConstituentEntities(request));
        generalSection.setExcludedEntities(bindExcludedEntities(request));
        result.markChanged();
        return result;
    }

    public BindingResult applyGeneralSectionListAction(HttpServletRequest request, GlobeReturn draft, String action) {
        BindingResult result = bindGeneralSection(request, draft);
        GeneralSection generalSection = ensureGeneralSection(draft);
        if (generalSection == null) {
            result.addMessage("WARNING - Le bloc GeneralSection n'a pas pu etre cree.");
            return result;
        }

        String actionName = getActionName(action);
        List<Integer> indexes = getActionIndexes(action);
        switch (actionName) {
            case "add-upe" -> {
                generalSection.getUltimateParentEntities().add(createBlankUpe());
                result.addMessage("INFO - Une entite mere ultime a ete ajoutee.");
            }
            case "remove-upe" -> {
                removeAt(generalSection.getUltimateParentEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite mere ultime a ete supprimee.");
            }
            case "add-ce" -> {
                generalSection.getConstituentEntities().add(createBlankConstituentEntity());
                result.addMessage("INFO - Une entite constitutive a ete ajoutee.");
            }
            case "remove-ce" -> {
                removeAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite constitutive a ete supprimee.");
            }
            case "add-ownership" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    entity.getOwnerships().add(createBlankOwnership());
                    result.addMessage("INFO - Une detention a ete ajoutee.");
                }
            }
            case "remove-ownership" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    removeAt(entity.getOwnerships(), getIndex(indexes, 1));
                    result.addMessage("INFO - La detention a ete supprimee.");
                }
            }
            case "add-ownership-change" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    entity.getOwnershipChanges().add(new OwnershipChange());
                    result.addMessage("INFO - Un changement de detention a ete ajoute.");
                }
            }
            case "remove-ownership-change" -> {
                ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
                if (entity != null) {
                    removeAt(entity.getOwnershipChanges(), getIndex(indexes, 1));
                    result.addMessage("INFO - Le changement de detention a ete supprime.");
                }
            }
            case "add-pre-ownership" -> {
                OwnershipChange change = getOwnershipChange(generalSection, indexes);
                if (change != null) {
                    change.getPreOwnerships().add(createBlankPreOwnership());
                    result.addMessage("INFO - Une detention anterieure a ete ajoutee.");
                }
            }
            case "remove-pre-ownership" -> {
                OwnershipChange change = getOwnershipChange(generalSection, indexes);
                if (change != null) {
                    removeAt(change.getPreOwnerships(), getIndex(indexes, 2));
                    result.addMessage("INFO - La detention anterieure a ete supprimee.");
                }
            }
            case "add-excluded-entity" -> {
                generalSection.getExcludedEntities().add(new ExcludedEntity());
                result.addMessage("INFO - Une entite exclue a ete ajoutee.");
            }
            case "remove-excluded-entity" -> {
                removeAt(generalSection.getExcludedEntities(), getIndex(indexes, 0));
                result.addMessage("INFO - L'entite exclue a ete supprimee.");
            }
            default -> result.addMessage("WARNING - Action de liste GeneralSection ignoree : " + actionName + ".");
        }
        result.markChanged();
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

    private List<Upe> bindUltimateParentEntities(HttpServletRequest request) {
        List<Upe> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.ultimateParentEntities")) {
            String prefix = "generalSection.ultimateParentEntities[" + index + "]";
            Upe entity = new Upe();
            entity.setIdentification(bindEntityIdentification(request, prefix + ".identification"));
            entity.setExcludedEntity(FormValueParser.parseBoolean(getParameter(request, prefix + ".excludedEntity")));
            entity.setExcludedUpeStatus(FormValueParser.cleanCode(getParameter(request, prefix + ".excludedUpeStatus")));
            entity.setArticle1035JurisdictionCode(
                    FormValueParser.cleanCode(getParameter(request, prefix + ".article1035JurisdictionCode")));
            entities.add(entity);
        }
        return entities;
    }

    private List<ConstituentEntity> bindConstituentEntities(HttpServletRequest request) {
        List<ConstituentEntity> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.constituentEntities")) {
            String prefix = "generalSection.constituentEntities[" + index + "]";
            ConstituentEntity entity = new ConstituentEntity();
            entity.setIdentification(bindEntityIdentification(request, prefix + ".identification"));
            entity.setOwnershipChanges(bindOwnershipChanges(request, prefix + ".ownershipChanges"));
            entity.setOwnerships(bindOwnerships(request, prefix + ".ownerships"));
            entity.setQiir(bindQiir(request, prefix + ".qiir"));
            entity.setQutpr(bindQutpr(request, prefix + ".qutpr"));
            entities.add(entity);
        }
        return entities;
    }

    private List<ExcludedEntity> bindExcludedEntities(HttpServletRequest request) {
        List<ExcludedEntity> entities = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, "generalSection.excludedEntities")) {
            String prefix = "generalSection.excludedEntities[" + index + "]";
            entities.add(bindExcludedEntity(request, prefix));
        }
        return entities;
    }

    private EntityIdentification bindEntityIdentification(HttpServletRequest request, String prefix) {
        EntityIdentification identification = new EntityIdentification();
        identification.setName(FormValueParser.clean(getParameter(request, prefix + ".name")));
        identification.setResidenceCountryCodes(bindUpperCodeList(request, prefix + ".residenceCountryCodes"));
        identification.setTins(bindTinList(request, prefix + ".tins"));
        identification.setRules(bindUpperCodeList(request, prefix + ".rules"));
        identification.setGlobeStatuses(bindUpperCodeList(request, prefix + ".globeStatuses"));
        return identification;
    }

    private List<Tin> bindTinList(HttpServletRequest request, String prefix) {
        List<Tin> tins = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            tins.add(bindTin(request, prefix + "[" + index + "]"));
        }
        return tins;
    }

    private Tin bindTin(HttpServletRequest request, String prefix) {
        Tin tin = new Tin();
        tin.setValue(FormValueParser.cleanIdentifier(getParameter(request, prefix + ".value", prefix)));
        tin.setIssuedBy(FormValueParser.cleanCode(getParameter(request, prefix + ".issuedBy")));
        tin.setTypeOfTin(FormValueParser.cleanCode(getParameter(request, prefix + ".typeOfTin")));
        tin.setUnknown(FormValueParser.parseBoolean(getParameter(request, prefix + ".unknown")));
        return tin;
    }

    private List<Ownership> bindOwnerships(HttpServletRequest request, String prefix) {
        List<Ownership> ownerships = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            ownerships.add(bindOwnership(request, prefix + "[" + index + "]"));
        }
        return ownerships;
    }

    private Ownership bindOwnership(HttpServletRequest request, String prefix) {
        Ownership ownership = new Ownership();
        ownership.setOwnershipType(FormValueParser.cleanCode(getParameter(request, prefix + ".ownershipType")));
        ownership.setOwnerTinDetail(bindTin(request, prefix + ".ownerTinDetail"));
        ownership.setOwnershipPercentage(parseReadablePercentage(getParameter(request, prefix + ".ownershipPercentage")));
        return ownership;
    }

    private List<OwnershipChange> bindOwnershipChanges(HttpServletRequest request, String prefix) {
        List<OwnershipChange> changes = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            changes.add(bindOwnershipChange(request, prefix + "[" + index + "]"));
        }
        return changes;
    }

    private OwnershipChange bindOwnershipChange(HttpServletRequest request, String prefix) {
        OwnershipChange change = new OwnershipChange();
        change.setChangeDate(FormValueParser.parseLocalDate(getParameter(request, prefix + ".changeDate")));
        change.setPreGlobeStatuses(bindUpperCodeList(request, prefix + ".preGlobeStatuses"));
        change.setPreOwnerships(bindPreOwnerships(request, prefix + ".preOwnerships"));
        return change;
    }

    private List<PreOwnership> bindPreOwnerships(HttpServletRequest request, String prefix) {
        List<PreOwnership> ownerships = new ArrayList<>();
        for (Integer index : getIndexedPositions(request, prefix)) {
            ownerships.add(bindPreOwnership(request, prefix + "[" + index + "]"));
        }
        return ownerships;
    }

    private PreOwnership bindPreOwnership(HttpServletRequest request, String prefix) {
        PreOwnership ownership = new PreOwnership();
        ownership.setOwnershipType(FormValueParser.cleanCode(getParameter(request, prefix + ".ownershipType")));
        ownership.setTin(bindTin(request, prefix + ".tin"));
        ownership.setPreOwnershipPercentage(
                parseReadablePercentage(getParameter(request, prefix + ".preOwnershipPercentage")));
        return ownership;
    }

    private Qiir bindQiir(HttpServletRequest request, String prefix) {
        Qiir qiir = new Qiir();
        qiir.setPopeIpe(FormValueParser.cleanCode(getParameter(request, prefix + ".popeIpe")));
        qiir.setException(bindQiirException(request, prefix + ".exception"));
        return qiir.hasAnyValue() ? qiir : null;
    }

    private QiirException bindQiirException(HttpServletRequest request, String prefix) {
        QiirException exception = new QiirException();
        String exceptionRule = FormValueParser.cleanUpper(getParameter(request, prefix + ".exceptionRule"));
        exception.setExceptionRule(exceptionRule);
        exception.setArt213(QiirException.RULE_ART_2_1_3.equals(exceptionRule)
                ? Boolean.TRUE
                : FormValueParser.parseBoolean(getParameter(request, prefix + ".art213")));
        exception.setArt215(QiirException.RULE_ART_2_1_5.equals(exceptionRule)
                ? Boolean.TRUE
                : FormValueParser.parseBoolean(getParameter(request, prefix + ".art215")));
        exception.setTin(bindTin(request, prefix + ".tin"));
        return exception.hasAnyValue() ? exception : null;
    }

    private Qutpr bindQutpr(HttpServletRequest request, String prefix) {
        Qutpr qutpr = new Qutpr();
        qutpr.setArt93(FormValueParser.parseBoolean(getParameter(request, prefix + ".art93")));
        qutpr.setAggregateOwnership(parseReadablePercentage(getParameter(request, prefix + ".aggregateOwnership")));
        qutpr.setUpeOwnership(FormValueParser.parseBoolean(getParameter(request, prefix + ".upeOwnership")));
        return qutpr.hasAnyValue() ? qutpr : null;
    }

    private ExcludedEntity bindExcludedEntity(HttpServletRequest request, String prefix) {
        ExcludedEntity entity = new ExcludedEntity();
        entity.setName(FormValueParser.clean(getParameter(request, prefix + ".name")));
        entity.setType(FormValueParser.cleanCode(getParameter(request, prefix + ".type")));
        entity.setChangedSincePreviousYear(
                FormValueParser.parseBoolean(getParameter(request, prefix + ".changedSincePreviousYear")));
        return entity;
    }

    private List<String> bindUpperCodeList(HttpServletRequest request, String parameterName) {
        return toUpperCaseValues(FormValueParser.parseStringList(getParameterValues(request, parameterName)));
    }

    private BigDecimal parseReadablePercentage(String value) {
        BigDecimal percentage = FormValueParser.parseBigDecimal(value);
        if (percentage == null) {
            return null;
        }
        return percentage.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    private Upe createBlankUpe() {
        Upe upe = new Upe();
        upe.setIdentification(new EntityIdentification());
        upe.setExcludedEntity(Boolean.FALSE);
        return upe;
    }

    private ConstituentEntity createBlankConstituentEntity() {
        ConstituentEntity entity = new ConstituentEntity();
        entity.setIdentification(new EntityIdentification());
        return entity;
    }

    private Ownership createBlankOwnership() {
        Ownership ownership = new Ownership();
        ownership.setOwnerTinDetail(new Tin());
        return ownership;
    }

    private PreOwnership createBlankPreOwnership() {
        PreOwnership ownership = new PreOwnership();
        ownership.setTin(new Tin());
        return ownership;
    }

    private OwnershipChange getOwnershipChange(GeneralSection generalSection, List<Integer> indexes) {
        ConstituentEntity entity = getAt(generalSection.getConstituentEntities(), getIndex(indexes, 0));
        return entity != null ? getAt(entity.getOwnershipChanges(), getIndex(indexes, 1)) : null;
    }

    private <T> T getAt(List<T> values, int index) {
        if (values == null || index < 0 || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private <T> void removeAt(List<T> values, int index) {
        if (values != null && index >= 0 && index < values.size()) {
            values.remove(index);
        }
    }

    private List<Integer> getIndexedPositions(HttpServletRequest request, String collectionPath) {
        if (request == null || collectionPath == null) {
            return Collections.emptyList();
        }
        Set<Integer> positions = new LinkedHashSet<>();
        String start = collectionPath + "[";
        for (String parameterName : request.getParameterMap().keySet()) {
            if (!parameterName.startsWith(start)) {
                continue;
            }
            int closeIndex = parameterName.indexOf(']', start.length());
            if (closeIndex < 0) {
                continue;
            }
            try {
                positions.add(Integer.parseInt(parameterName.substring(start.length(), closeIndex)));
            } catch (NumberFormatException exception) {
                // Ignore malformed form field names.
            }
        }
        List<Integer> sortedPositions = new ArrayList<>(positions);
        Collections.sort(sortedPositions);
        return sortedPositions;
    }

    private String getActionName(String action) {
        String cleanAction = FormValueParser.clean(action);
        if (cleanAction == null) {
            return "";
        }
        int separatorIndex = cleanAction.indexOf(':');
        return separatorIndex >= 0 ? cleanAction.substring(0, separatorIndex) : cleanAction;
    }

    private List<Integer> getActionIndexes(String action) {
        String cleanAction = FormValueParser.clean(action);
        if (cleanAction == null) {
            return Collections.emptyList();
        }
        String[] parts = cleanAction.split(":");
        List<Integer> indexes = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            try {
                indexes.add(Integer.parseInt(parts[i]));
            } catch (NumberFormatException exception) {
                indexes.add(-1);
            }
        }
        return indexes;
    }

    private int getIndex(List<Integer> indexes, int position) {
        if (indexes == null || position < 0 || position >= indexes.size()) {
            return -1;
        }
        return indexes.get(position);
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
