package fr.openglobexml.model.sample;

import fr.openglobexml.model.AccountingInfo;
import fr.openglobexml.model.FilingEntity;
import fr.openglobexml.model.FilingInfo;
import fr.openglobexml.model.GeneralSection;
import fr.openglobexml.model.GlobeReturn;
import fr.openglobexml.model.MessageSpec;
import fr.openglobexml.model.ReportingPeriod;
import fr.openglobexml.model.UTPRAttribution;

/**
 * Fabrique de brouillons GIR pour les futurs ecrans de test.
 */
public final class SampleGlobeReturnFactory {

    private SampleGlobeReturnFactory() {
    }

    public static GlobeReturn createEmptyDraft() {
        GlobeReturn draft = new GlobeReturn();

        FilingInfo filingInfo = new FilingInfo();
        filingInfo.setFilingEntity(new FilingEntity());
        filingInfo.setAccountingInfo(new AccountingInfo());
        filingInfo.setPeriod(new ReportingPeriod());

        draft.setMessageSpec(new MessageSpec());
        draft.setFilingInfo(filingInfo);
        draft.setGeneralSection(new GeneralSection());
        draft.setUtprAttribution(new UTPRAttribution());

        return draft;
    }
}
