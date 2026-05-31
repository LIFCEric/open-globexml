package fr.openglobexml.service.draft;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.AdditionalDataPoint;
import fr.openglobexml.model.ConstituentEntity;
import fr.openglobexml.model.DocSpec;
import fr.openglobexml.model.EntityIdentification;
import fr.openglobexml.model.ExcludedEntity;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeTax;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.IirAllocation;
import fr.openglobexml.model.JurisdictionSection;
import fr.openglobexml.model.JurisdictionTaxingRight;
import fr.openglobexml.model.LowTaxConstituentEntity;
import fr.openglobexml.model.LowTaxJurisdiction;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.Ownership;
import fr.openglobexml.model.OwnershipChange;
import fr.openglobexml.model.ParentEntityAllocation;
import fr.openglobexml.model.PreOwnership;
import fr.openglobexml.model.Qiir;
import fr.openglobexml.model.QiirException;
import fr.openglobexml.model.Qutpr;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.Summary;
import fr.openglobexml.model.Tin;
import fr.openglobexml.model.UTPRAttribution;
import fr.openglobexml.model.Upe;
import fr.openglobexml.model.UtprAttributionLine;
import fr.openglobexml.model.sample.SampleGlobeReturnFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Gere le brouillon de declaration GloBE pendant la saisie utilisateur.
 */
public class GlobeReturnDraftService {

    public GlobeReturn createNewDraft() {
        GlobeReturn draft = SampleGlobeReturnFactory.createEmptyDraft();
        return ensureDraft(draft);
    }

    public GlobeReturn ensureDraft(GlobeReturn existingDraft) {
        GlobeReturn draft = existingDraft != null ? existingDraft : createNewDraft();

        if (draft.getMessageSpec() == null) {
            draft.setMessageSpec(new MessageSpec());
        }
        if (draft.getFilingInfo() == null) {
            draft.setFilingInfo(new FilingInfo());
        }
        ensureFilingInfo(draft.getFilingInfo());
        if (draft.getGeneralSection() == null) {
            draft.setGeneralSection(new GeneralSection());
        }
        if (draft.getSummaries() == null) {
            draft.setSummaries(new ArrayList<>());
        }
        if (draft.getJurisdictionSections() == null) {
            draft.setJurisdictionSections(new ArrayList<>());
        }
        if (draft.getUtprAttributions() == null) {
            draft.setUtprAttributions(new ArrayList<>());
        }
        if (draft.getUtprAttributions().isEmpty()) {
            draft.getUtprAttributions().add(new UTPRAttribution());
        }

        return draft;
    }

    public void resetDraft(GlobeReturn draft) {
        if (draft == null) {
            return;
        }

        draft.setVersion(null);
        draft.setMessageSpec(new MessageSpec());

        FilingInfo filingInfo = new FilingInfo();
        ensureFilingInfo(filingInfo);
        draft.setFilingInfo(filingInfo);

        draft.setGeneralSection(new GeneralSection());
        draft.setSummaries(new ArrayList<>());
        draft.setJurisdictionSections(new ArrayList<>());

        List<UTPRAttribution> utprAttributions = new ArrayList<>();
        utprAttributions.add(new UTPRAttribution());
        draft.setUtprAttributions(utprAttributions);
    }

    public boolean isDraftStarted(GlobeReturn draft) {
        if (draft == null) {
            return false;
        }

        return hasMessageSpecData(draft.getMessageSpec())
                || hasFilingInfoData(draft.getFilingInfo())
                || hasGeneralSectionData(draft.getGeneralSection())
                || hasStartedSummaries(draft.getSummaries())
                || hasStartedJurisdictionSections(draft.getJurisdictionSections())
                || hasStartedUtprAttributions(draft.getUtprAttributions());
    }

    public boolean isReadyForSummary(GlobeReturn draft) {
        if (draft == null) {
            return false;
        }
        return isFilingInfoSufficient(draft.getFilingInfo())
                && isGeneralSectionSufficient(draft.getGeneralSection());
    }

    public boolean isReadyForJurisdictionSections(GlobeReturn draft) {
        if (draft == null) {
            return false;
        }
        return hasIdentifiedJurisdiction(draft)
                || hasIdentifiedEntity(draft.getFilingInfo())
                || hasIdentifiedEntity(draft.getGeneralSection());
    }

    public boolean isReadyForExport(GlobeReturn draft) {
        if (draft == null
                || draft.getMessageSpec() == null
                || draft.getFilingInfo() == null
                || draft.getGeneralSection() == null) {
            return false;
        }

        return draft.getMessageSpec().isComplete()
                && draft.getFilingInfo().isComplete()
                && draft.getGeneralSection().isComplete()
                && hasCompleteSummaries(draft.getSummaries())
                && hasCompleteJurisdictionSections(draft.getJurisdictionSections())
                && hasOnlyCompleteStartedUtprAttributions(draft.getUtprAttributions());
    }

    private void ensureFilingInfo(FilingInfo filingInfo) {
        if (filingInfo.getFilingEntity() == null) {
            filingInfo.setFilingEntity(new FilingEntity());
        }
        if (filingInfo.getAccountingInfo() == null) {
            filingInfo.setAccountingInfo(new AccountingInfo());
        }
        if (filingInfo.getPeriod() == null) {
            filingInfo.setPeriod(new ReportingPeriod());
        }
    }

    private boolean isFilingInfoSufficient(FilingInfo filingInfo) {
        if (filingInfo == null || filingInfo.getPeriod() == null) {
            return false;
        }
        return hasText(filingInfo.getMneGroupName())
                && hasIdentifiedEntity(filingInfo)
                && filingInfo.getPeriod().isChronologicallyValid();
    }

    private boolean isGeneralSectionSufficient(GeneralSection generalSection) {
        return generalSection != null
                && (hasValues(generalSection.getRecipientJurisdictionCodes())
                        || hasIdentifiedEntity(generalSection));
    }

    private boolean hasIdentifiedJurisdiction(GlobeReturn draft) {
        GeneralSection generalSection = draft.getGeneralSection();
        if (generalSection != null && hasTextValue(generalSection.getRecipientJurisdictionCodes())) {
            return true;
        }
        if (hasTextJurisdiction(draft.getSummaries())) {
            return true;
        }
        return hasTextJurisdictionSection(draft.getJurisdictionSections());
    }

    private boolean hasIdentifiedEntity(FilingInfo filingInfo) {
        if (filingInfo == null || filingInfo.getFilingEntity() == null) {
            return false;
        }
        FilingEntity entity = filingInfo.getFilingEntity();
        return hasText(entity.getName()) || hasText(entity.getTin()) || hasText(entity.getResidenceCountryCode());
    }

    private boolean hasIdentifiedEntity(GeneralSection generalSection) {
        if (generalSection == null) {
            return false;
        }
        return hasIdentifiedUpe(generalSection.getUltimateParentEntities())
                || hasIdentifiedConstituentEntity(generalSection.getConstituentEntities())
                || hasIdentifiedExcludedEntity(generalSection.getExcludedEntities());
    }

    private boolean hasIdentifiedUpe(List<Upe> entities) {
        if (entities == null) {
            return false;
        }
        return entities.stream().anyMatch(entity ->
                entity != null && hasEntityIdentificationData(entity.getIdentification()));
    }

    private boolean hasIdentifiedConstituentEntity(List<ConstituentEntity> entities) {
        if (entities == null) {
            return false;
        }
        return entities.stream().anyMatch(entity ->
                entity != null && (hasEntityIdentificationData(entity.getIdentification())
                        || hasOwnershipData(entity.getOwnerships())
                        || hasOwnershipChangeData(entity.getOwnershipChanges())
                        || hasQiirData(entity.getQiir())
                        || hasQutprData(entity.getQutpr())));
    }

    private boolean hasIdentifiedExcludedEntity(List<ExcludedEntity> entities) {
        if (entities == null) {
            return false;
        }
        return entities.stream().anyMatch(entity ->
                entity != null && (hasText(entity.getName()) || hasText(entity.getType())));
    }

    private boolean hasMessageSpecData(MessageSpec messageSpec) {
        return messageSpec != null
                && (hasText(messageSpec.getSendingEntityIn())
                        || hasText(messageSpec.getTransmittingCountry())
                        || hasText(messageSpec.getReceivingCountry())
                        || hasText(messageSpec.getMessageType())
                        || hasText(messageSpec.getMessageRefId())
                        || hasText(messageSpec.getMessageTypeIndic())
                        || messageSpec.getReportingPeriod() != null
                        || messageSpec.getTimestamp() != null
                        || hasText(messageSpec.getContact())
                        || hasText(messageSpec.getWarning()));
    }

    private boolean hasFilingInfoData(FilingInfo filingInfo) {
        return filingInfo != null
                && (hasDocSpecData(filingInfo.getDocSpec())
                        || hasFilingEntityData(filingInfo.getFilingEntity())
                        || hasAccountingInfoData(filingInfo.getAccountingInfo())
                        || hasReportingPeriodData(filingInfo.getPeriod())
                        || hasText(filingInfo.getMneGroupName())
                        || hasText(filingInfo.getAdditionalInfo()));
    }

    private boolean hasGeneralSectionData(GeneralSection generalSection) {
        return generalSection != null
                && (hasDocSpecData(generalSection.getDocSpec())
                        || hasTextValue(generalSection.getRecipientJurisdictionCodes())
                        || hasValues(generalSection.getUltimateParentEntities())
                        || hasValues(generalSection.getConstituentEntities())
                        || hasValues(generalSection.getExcludedEntities())
                        || generalSection.getUnreportedChangesInCorporateStructure() != null
                        || hasText(generalSection.getAdditionalInfo())
                        || hasValues(generalSection.getAdditionalDataPoints()));
    }

    private boolean hasFilingEntityData(FilingEntity entity) {
        return entity != null
                && (hasText(entity.getName())
                        || hasText(entity.getTin())
                        || hasText(entity.getTinIssuedBy())
                        || hasText(entity.getTinType())
                        || hasText(entity.getResidenceCountryCode())
                        || hasText(entity.getRole()));
    }

    private boolean hasAccountingInfoData(AccountingInfo accountingInfo) {
        return accountingInfo != null
                && (hasText(accountingInfo.getConsolidatedFinancialStatementType())
                        || hasText(accountingInfo.getFinancialAccountingStandard())
                        || hasText(accountingInfo.getCurrencyCode()));
    }

    private boolean hasReportingPeriodData(ReportingPeriod period) {
        return period != null && (period.getStartDate() != null || period.getEndDate() != null);
    }

    private boolean hasDocSpecData(DocSpec docSpec) {
        return docSpec != null
                && (hasText(docSpec.getDocTypeIndic())
                        || hasText(docSpec.getDocRefId())
                        || hasText(docSpec.getCorrDocRefId()));
    }

    private boolean hasEntityIdentificationData(EntityIdentification identification) {
        return identification != null
                && (hasText(identification.getName())
                        || hasTextValue(identification.getResidenceCountryCodes())
                        || hasTinData(identification.getTins())
                        || hasTextValue(identification.getRules())
                        || hasTextValue(identification.getGlobeStatuses()));
    }

    private boolean hasTinData(List<Tin> tins) {
        if (tins == null) {
            return false;
        }
        return tins.stream().anyMatch(tin ->
                tin != null && (hasText(tin.getValue())
                        || hasText(tin.getIssuedBy())
                        || hasText(tin.getTypeOfTin())
                        || tin.getUnknown() != null));
    }

    private boolean hasTinData(Tin tin) {
        return tin != null && (hasText(tin.getValue())
                || hasText(tin.getIssuedBy())
                || hasText(tin.getTypeOfTin())
                || tin.getUnknown() != null);
    }

    private boolean hasOwnershipData(List<Ownership> ownerships) {
        if (ownerships == null) {
            return false;
        }
        return ownerships.stream().anyMatch(ownership ->
                ownership != null && (hasText(ownership.getOwnershipType())
                        || hasTinData(ownership.getOwnerTinDetail())
                        || ownership.getOwnershipPercentage() != null));
    }

    private boolean hasOwnershipChangeData(List<OwnershipChange> changes) {
        if (changes == null) {
            return false;
        }
        return changes.stream().anyMatch(change ->
                change != null && (change.getChangeDate() != null
                        || hasTextValue(change.getPreGlobeStatuses())
                        || hasPreOwnershipData(change.getPreOwnerships())));
    }

    private boolean hasPreOwnershipData(List<PreOwnership> ownerships) {
        if (ownerships == null) {
            return false;
        }
        return ownerships.stream().anyMatch(ownership ->
                ownership != null && (hasText(ownership.getOwnershipType())
                        || hasTinData(ownership.getTin())
                        || ownership.getPreOwnershipPercentage() != null));
    }

    private boolean hasQiirData(Qiir qiir) {
        if (qiir == null) {
            return false;
        }
        QiirException exception = qiir.getException();
        return hasText(qiir.getPopeIpe())
                || exception != null && (hasText(exception.getExceptionRule())
                        || exception.getArt213() != null
                        || exception.getArt215() != null
                        || hasTinData(exception.getTin()));
    }

    private boolean hasQutprData(Qutpr qutpr) {
        return qutpr != null && (qutpr.getArt93() != null
                || qutpr.getAggregateOwnership() != null
                || qutpr.getUpeOwnership() != null);
    }

    private boolean hasStartedSummaries(List<Summary> summaries) {
        if (summaries == null) {
            return false;
        }
        return summaries.stream().anyMatch(summary ->
                summary != null && (hasDocSpecData(summary.getDocSpec())
                        || hasTextValue(summary.getRecipientJurisdictionCodes())
                        || hasText(summary.getJurisdictionCode())
                        || hasText(summary.getSubgroupType())
                        || hasText(summary.getSubgroupTin())
                        || hasTextValue(summary.getJurisdictionsWithTaxingRights())
                        || hasTextValue(summary.getSafeHarbours())
                        || hasText(summary.getEtrRange())
                        || summary.getSbieNotApplicable() != null
                        || summary.getSbieNoTopUpTax() != null
                        || hasText(summary.getQdmttTopUpTaxRange())
                        || hasText(summary.getGlobeTopUpTaxRange())
                        || hasText(summary.getDifferentDomesticTopUpTaxRange())
                        || hasText(summary.getAdditionalInfo())
                        || hasAdditionalDataPointData(summary.getAdditionalDataPoints())));
    }

    private boolean hasStartedJurisdictionSections(List<JurisdictionSection> sections) {
        if (sections == null) {
            return false;
        }
        return sections.stream().anyMatch(section ->
                section != null && (hasDocSpecData(section.getDocSpec())
                        || hasTextValue(section.getRecipientJurisdictionCodes())
                        || hasText(section.getJurisdictionCode())
                        || hasTaxingRightData(section.getTaxingRights())
                        || hasText(section.getLocalCurrencyCode())
                        || section.getSafeHarbourAndExclusion() != null
                        || section.getEtrComputation() != null
                        || section.getTopUpTaxComputation() != null
                        || hasGlobeTaxData(section.getGlobeTax())
                        || hasLowTaxJurisdictionData(section.getLowTaxJurisdiction())
                        || hasText(section.getAdditionalInfo())
                        || hasAdditionalDataPointData(section.getAdditionalDataPoints())));
    }

    private boolean hasTaxingRightData(List<JurisdictionTaxingRight> taxingRights) {
        if (taxingRights == null) {
            return false;
        }
        return taxingRights.stream().anyMatch(item -> item != null && item.hasAnyValue());
    }

    private boolean hasGlobeTaxData(GlobeTax globeTax) {
        return globeTax != null && globeTax.hasAnyValue();
    }

    private boolean hasLowTaxJurisdictionData(LowTaxJurisdiction lowTaxJurisdiction) {
        if (lowTaxJurisdiction == null) {
            return false;
        }
        return lowTaxJurisdiction.hasAnyValue()
                || hasLowTaxConstituentEntityData(lowTaxJurisdiction.getLowTaxConstituentEntities());
    }

    private boolean hasLowTaxConstituentEntityData(List<LowTaxConstituentEntity> entities) {
        if (entities == null) {
            return false;
        }
        return entities.stream().anyMatch(entity ->
                entity != null && (entity.hasAnyValue() || hasIirAllocationData(entity.getIirAllocations())));
    }

    private boolean hasIirAllocationData(List<IirAllocation> allocations) {
        if (allocations == null) {
            return false;
        }
        return allocations.stream().anyMatch(allocation ->
                allocation != null && (allocation.hasAnyValue()
                        || hasParentEntityAllocationData(allocation.getParentEntities())));
    }

    private boolean hasParentEntityAllocationData(List<ParentEntityAllocation> allocations) {
        if (allocations == null) {
            return false;
        }
        return allocations.stream().anyMatch(allocation -> allocation != null && allocation.hasAnyValue());
    }

    private boolean hasStartedUtprAttributions(List<UTPRAttribution> attributions) {
        if (attributions == null) {
            return false;
        }
        return attributions.stream().anyMatch(this::hasUtprAttributionData);
    }

    private boolean hasUtprAttributionData(UTPRAttribution attribution) {
        return attribution != null
                && (hasDocSpecData(attribution.getDocSpec())
                        || hasTextValue(attribution.getRecipientJurisdictionCodes())
                        || hasValues(attribution.getAttributionLines())
                        || hasText(attribution.getAdditionalInfo())
                        || hasAdditionalDataPointData(attribution.getAdditionalDataPoints()));
    }

    private boolean hasAdditionalDataPointData(List<AdditionalDataPoint> points) {
        if (points == null) {
            return false;
        }
        return points.stream().anyMatch(point -> point != null && point.hasAnyValue());
    }

    private boolean hasTextJurisdiction(List<Summary> summaries) {
        if (summaries == null) {
            return false;
        }
        return summaries.stream().anyMatch(summary ->
                summary != null && hasText(summary.getJurisdictionCode()));
    }

    private boolean hasTextJurisdictionSection(List<JurisdictionSection> sections) {
        if (sections == null) {
            return false;
        }
        return sections.stream().anyMatch(section ->
                section != null && hasText(section.getJurisdictionCode()));
    }

    private boolean hasCompleteSummaries(List<Summary> summaries) {
        return hasValues(summaries) && summaries.stream().allMatch(summary -> summary != null && summary.isComplete());
    }

    private boolean hasCompleteJurisdictionSections(List<JurisdictionSection> sections) {
        return hasValues(sections) && sections.stream().allMatch(section -> section != null && section.isComplete());
    }

    private boolean hasOnlyCompleteStartedUtprAttributions(List<UTPRAttribution> attributions) {
        if (attributions == null) {
            return true;
        }
        return attributions.stream()
                .filter(this::hasUtprAttributionData)
                .allMatch(attribution -> attribution != null && attribution.isComplete());
    }

    private boolean hasTextValue(List<String> values) {
        if (values == null) {
            return false;
        }
        return values.stream().anyMatch(this::hasText);
    }

    private boolean hasValues(List<?> values) {
        return values != null && !values.isEmpty();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
