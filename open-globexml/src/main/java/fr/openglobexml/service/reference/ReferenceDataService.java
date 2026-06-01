package fr.openglobexml.service.reference;

import java.util.List;

/**
 * Fournit les valeurs de referentiel necessaires aux formulaires de saisie.
 */
public class ReferenceDataService {

    // Listes codees en dur au demarrage. Elles pourront etre extraites du XSD
    // ou d'un referentiel dedie lorsque la couche formulaire sera stabilisee.
    private static final List<ReferenceOption> MESSAGE_TYPE_INDIC_OPTIONS = List.of(
            option("GIR101", "Nouvelles donnees", "The message contains new information"),
            option("GIR102", "Corrections / suppressions", "Corrections for previously sent information"),
            option("GIR103", "Absence de donnees a declarer", "No data to report")
    );

    private static final List<ReferenceOption> DOC_TYPE_INDIC_OPTIONS = List.of(
            option("OECD0", "Renvoi de donnée"),
            option("OECD1", "Nouvelle donnée"),
            option("OECD2", "Correction"),
            option("OECD3", "Suppression"),
            option("OECD10", "Renvoi de donnée de test"),
            option("OECD11", "Nouvelle donnée de test"),
            option("OECD12", "Correction de donnée de test"),
            option("OECD13", "Suppression de donnée de test")
    );

    private static final List<ReferenceOption> FILING_ENTITY_ROLE_OPTIONS = List.of(
            option("GIR401", "Entite mere ultime"),
            option("GIR402", "Entite declarante designee"),
            option("GIR403", "Entite locale designee"),
            option("GIR404", "Entite constitutive"),
            option("GIR405", "Autre")
    );

    private static final List<ReferenceOption> CFS_OF_UPE_OPTIONS = List.of(
            option("GIR501", "\u00C9tats financiers consolid\u00E9s \u2014 sous-paragraphe a"),
            option("GIR502", "\u00C9tats financiers consolid\u00E9s \u2014 sous-paragraphe b"),
            option("GIR503", "\u00C9tats financiers consolid\u00E9s \u2014 sous-paragraphe c"),
            option("GIR504", "\u00C9tats financiers consolid\u00E9s \u2014 sous-paragraphe d")
    );

    private static final List<ReferenceOption> TIN_TYPE_OPTIONS = List.of(
            option("GIR3001", "Numero d'identification fiscale"),
            option("GIR3002", "Numero fonctionnel equivalent"),
            option("GIR3003", "Numero designe GIR"),
            option("GIR3004", "Non requis / NOTIN")
    );

    private static final List<ReferenceOption> GLOBE_STATUS_OPTIONS = List.of(
            option("GIR301", "Entite constitutive"),
            option("GIR305", "Etablissement stable"),
            option("GIR313", "JV"),
            option("GIR314", "Filiale de JV"),
            option("GIR316", "Entite exclue"),
            option("GIR318", "Non membre du groupe")
    );

    private static final List<ReferenceOption> RULES_OPTIONS = List.of(
            option("GIR201", "QIIR autres juridictions"),
            option("GIR202", "QIIR autres juridictions et juridiction parente"),
            option("GIR203", "QUTPR"),
            option("GIR204", "QDMTT"),
            option("GIR205", "Non applicable")
    );

    private static final List<ReferenceOption> OWNERSHIP_TYPE_OPTIONS = List.of(
            option("GIR801", "UPE"),
            option("GIR802", "Entites constitutives"),
            option("GIR803", "JV"),
            option("GIR804", "Filiales de JV"),
            option("GIR805", "Entites exclues agregees"),
            option("GIR806", "Non membres du groupe agreges")
    );

    private static final List<ReferenceOption> EXCLUDED_UPE_STATUS_OPTIONS = List.of(
            option("GIR601", "Governmental Entity"),
            option("GIR602", "International Organisation"),
            option("GIR603", "Non-profit Organisation"),
            option("GIR604", "Pension Fund"),
            option("GIR605", "Investment Fund that is an UPE"),
            option("GIR606", "Real Estate Investment Vehicle that is an UPE")
    );

    private static final List<ReferenceOption> PRE_GLOBE_STATUS_OPTIONS = List.of(
            option("GIR701", "Constituent Entity"),
            option("GIR702", "Flow-Through Entity - Tax Transparent"),
            option("GIR703", "Flow-Through Entity - Reverse Hybrid"),
            option("GIR704", "Hybrid Entity"),
            option("GIR705", "Permanent Establishment"),
            option("GIR706", "Main Entity"),
            option("GIR707", "Minority-Owned Parent Entity"),
            option("GIR708", "Minority-Owned Subsidiary"),
            option("GIR709", "Minority-Owned Constituent Entity"),
            option("GIR710", "Investment Entity"),
            option("GIR711", "Insurance Investment Entity"),
            option("GIR712", "Securitisation Entity"),
            option("GIR713", "JV"),
            option("GIR714", "JV Subsidiary"),
            option("GIR715", "Non-Material Constituent Entity"),
            option("GIR716", "POPE"),
            option("GIR717", "Intermediate Parent Entity"),
            option("GIR718", "Ultimate Parent Entity"),
            option("GIR719", "Excluded Entity"),
            option("GIR720", "Parent Entity required to apply a QIIR under Art. 10.3.5"),
            option("GIR721", "Non-Group member")
    );

    private static final List<ReferenceOption> POPE_IPE_OPTIONS = List.of(
            option("GIR901", "POPE"),
            option("GIR902", "Intermediate Parent Entity"),
            option("GIR903", "Parent Entity required to apply a QIIR under Art. 10.3.5")
    );

    private static final List<ReferenceOption> EXCLUDED_ENTITY_TYPE_OPTIONS = List.of(
            option("GIR1001", "Governmental Entity"),
            option("GIR1002", "International Organisation"),
            option("GIR1003", "Non-profit Organisation"),
            option("GIR1004", "Pension Fund"),
            option("GIR1005", "Investment Fund that is an UPE"),
            option("GIR1006", "Real Estate Investment Vehicle that is an UPE"),
            option("GIR1007", "Entity owned by Excluded Entities under Article 1.5.2(a)"),
            option("GIR1008", "Entity owned by Excluded Entities under Article 1.5.2(b)")
    );

    private static final List<ReferenceOption> SAFE_HARBOUR_OPTIONS = List.of(
            option("GIR1201", "Exclusion de minimis"),
            option("GIR1202", "Regime de protection QDMTT"),
            option("GIR1203", "CbCR transitoire - test de minimis"),
            option("GIR1204", "CbCR transitoire - test ETR"),
            option("GIR1205", "CbCR transitoire - test du benefice courant"),
            option("GIR1206", "Regime de protection UTPR transitoire"),
            option("GIR1207", "Regime permanent - test de minimis"),
            option("GIR1208", "Regime permanent - test ETR"),
            option("GIR1209", "Regime permanent - test du benefice courant")
    );

    private static final List<ReferenceOption> ETR_RANGE_OPTIONS = List.of(
            option("GIR1301", "Moins de 2,5%"),
            option("GIR1302", "2,5% a moins de 5%"),
            option("GIR1303", "5% a moins de 7,5%"),
            option("GIR1304", "7,5% a moins de 10%"),
            option("GIR1305", "10% a moins de 12,5%"),
            option("GIR1306", "12,5% a moins de 15%"),
            option("GIR1307", "15% a moins de 17,5%"),
            option("GIR1308", "17,5% a moins de 20%"),
            option("GIR1309", "20% a moins de 22,5%"),
            option("GIR1310", "22,5% a moins de 25%"),
            option("GIR1311", "25% a moins de 27,5%"),
            option("GIR1312", "27,5% a moins de 30%"),
            option("GIR1313", "30% ou plus"),
            option("GIR1314", "Section 3.2 non completee")
    );

    private static final List<ReferenceOption> TOP_UP_TAX_RANGE_OPTIONS = List.of(
            option("GIR1401", "Aucun impot complementaire du"),
            option("GIR1402", "Moins de 1 million EUR"),
            option("GIR1403", "1 million a moins de 5 millions EUR"),
            option("GIR1404", "5 millions a moins de 25 millions EUR"),
            option("GIR1405", "25 millions a moins de 50 millions EUR"),
            option("GIR1406", "50 millions a moins de 75 millions EUR"),
            option("GIR1407", "75 millions a moins de 100 millions EUR"),
            option("GIR1408", "100 millions a moins de 250 millions EUR"),
            option("GIR1409", "250 millions EUR ou plus")
    );

    private static final List<ReferenceOption> GLOBE_TOP_UP_TAX_RANGE_OPTIONS = List.of(
            option("GIR1501", "Aucun impot complementaire du"),
            option("GIR1502", "Moins de 1 million EUR"),
            option("GIR1503", "1 million a moins de 5 millions EUR"),
            option("GIR1504", "5 millions a moins de 25 millions EUR"),
            option("GIR1505", "25 millions a moins de 50 millions EUR"),
            option("GIR1506", "50 millions a moins de 75 millions EUR"),
            option("GIR1507", "75 millions a moins de 100 millions EUR"),
            option("GIR1508", "100 millions a moins de 250 millions EUR"),
            option("GIR1509", "250 millions EUR ou plus")
    );

    private static final List<ReferenceOption> TYPE_OF_SUBGROUP_OPTIONS = List.of(
            option("GIR1101", "Constituent Entities"),
            option("GIR1102", "Minority-Owned Subgroup"),
            option("GIR1103", "Standalone MOCEs"),
            option("GIR1104", "Investment Entities"),
            option("GIR1105", "JV Group"),
            option("GIR1106", "Stateless Constituent Entity")
    );

    private static final List<ReferenceOption> ETR_TYPE_OF_SUBGROUP_OPTIONS = List.of(
            option("GIR1601", "Constituent Entities"),
            option("GIR1602", "Minority-Owned Subgroup"),
            option("GIR1603", "Standalone MOCEs"),
            option("GIR1604", "Investment Entities"),
            option("GIR1605", "JV Group"),
            option("GIR1606", "Stateless Constituent Entity"),
            option("GIR1607", "Transitional CbCR Safe Harbour - Constituent Entities"),
            option("GIR1608", "Transitional CbCR Safe Harbour - JV Group"),
            option("GIR1609", "Transitional UTPR Safe Harbour")
    );

    private static final List<ReferenceOption> DE_MINIMIS_SIMPLE_BASIS_OPTIONS = List.of(
            option("GIR2901", "De minimis election"),
            option("GIR2902", "Simplified Calculation for Non-material Constituent Entities")
    );

    // TODO: the XSD lists are long. Expose the most common values first and keep free text/datalist entry enabled.
    private static final List<ReferenceOption> ADJUSTMENT_ITEM_OPTIONS = List.of(
            option("GIR2001", "Net Taxes Expense - Article 3.2.1(a)"),
            option("GIR2002", "Excluded Dividends - Article 3.2.1(b)"),
            option("GIR2003", "Excluded Equity Gain or Loss - Article 3.2.1(c)"),
            option("GIR2004", "Included Revaluation Method Gain or Loss - Article 3.2.1(d)"),
            option("GIR2005", "Gain or loss from disposition under Article 6.3"),
            option("GIR2006", "Asymmetric Foreign Currency Gains or Losses")
    );

    private static final List<ReferenceOption> CURRENT_ADJUSTED_TAX_OPTIONS = List.of(
            option("GIR2401", "Covered Tax accrued as an expense"),
            option("GIR2402", "Uncertain tax position from prior year"),
            option("GIR2403", "Refundable / transferable tax credits"),
            option("GIR2404", "Qualified Flow-through Tax Benefits"),
            option("GIR2405", "Current tax expense on excluded income"),
            option("GIR2406", "Other tax credits not reducing current tax expense")
    );

    private static final List<ReferenceOption> DEFERRED_ADJUSTED_TAX_OPTIONS = List.of(
            option("GIR2501", "Deferred tax expense on excluded items"),
            option("GIR2502", "Deferred tax expense on Disallowed Accruals"),
            option("GIR2503", "Deferred tax expense on Unclaimed Accruals"),
            option("GIR2504", "Valuation adjustment on deferred tax asset"),
            option("GIR2505", "Deferred tax expense from tax rate change"),
            option("GIR2506", "Deferred tax expense from tax credits")
    );

    private static final List<ReferenceOption> COMMON_COUNTRY_CODES = List.of(
            option("FR", "France"),
            option("DE", "Allemagne"),
            option("IT", "Italie"),
            option("ES", "Espagne"),
            option("NL", "Pays-Bas"),
            option("BE", "Belgique"),
            option("LU", "Luxembourg"),
            option("IE", "Irlande"),
            option("GB", "Royaume-Uni"),
            option("US", "Etats-Unis")
    );

    private static final List<ReferenceOption> COMMON_CURRENCY_CODES = List.of(
            option("EUR", "Euro"),
            option("USD", "Dollar americain"),
            option("GBP", "Livre sterling"),
            option("CHF", "Franc suisse")
    );

    public List<ReferenceOption> getMessageTypeIndicOptions() {
        return MESSAGE_TYPE_INDIC_OPTIONS;
    }

    public List<ReferenceOption> getDocTypeIndicOptions() {
        return DOC_TYPE_INDIC_OPTIONS;
    }

    public List<ReferenceOption> getFilingEntityRoleOptions() {
        return FILING_ENTITY_ROLE_OPTIONS;
    }

    public List<ReferenceOption> getCfsOfUpeOptions() {
        return CFS_OF_UPE_OPTIONS;
    }

    public List<ReferenceOption> getTinTypeOptions() {
        return TIN_TYPE_OPTIONS;
    }

    public List<ReferenceOption> getGlobeStatusOptions() {
        return GLOBE_STATUS_OPTIONS;
    }

    public List<ReferenceOption> getRulesOptions() {
        return RULES_OPTIONS;
    }

    public List<ReferenceOption> getOwnershipTypeOptions() {
        return OWNERSHIP_TYPE_OPTIONS;
    }

    public List<ReferenceOption> getExcludedUpeStatusOptions() {
        return EXCLUDED_UPE_STATUS_OPTIONS;
    }

    public List<ReferenceOption> getPreGlobeStatusOptions() {
        return PRE_GLOBE_STATUS_OPTIONS;
    }

    public List<ReferenceOption> getPopeIpeOptions() {
        return POPE_IPE_OPTIONS;
    }

    public List<ReferenceOption> getExcludedEntityTypeOptions() {
        return EXCLUDED_ENTITY_TYPE_OPTIONS;
    }

    public List<ReferenceOption> getSafeHarbourOptions() {
        return SAFE_HARBOUR_OPTIONS;
    }

    public List<ReferenceOption> getEtrRangeOptions() {
        return ETR_RANGE_OPTIONS;
    }

    public List<ReferenceOption> getTopUpTaxRangeOptions() {
        return TOP_UP_TAX_RANGE_OPTIONS;
    }

    public List<ReferenceOption> getGlobeTopUpTaxRangeOptions() {
        return GLOBE_TOP_UP_TAX_RANGE_OPTIONS;
    }

    public List<ReferenceOption> getTypeOfSubGroupOptions() {
        return TYPE_OF_SUBGROUP_OPTIONS;
    }

    public List<ReferenceOption> getEtrTypeOfSubGroupOptions() {
        return ETR_TYPE_OF_SUBGROUP_OPTIONS;
    }

    public List<ReferenceOption> getDeMinimisSimpleBasisOptions() {
        return DE_MINIMIS_SIMPLE_BASIS_OPTIONS;
    }

    public List<ReferenceOption> getAdjustmentItemOptions() {
        return ADJUSTMENT_ITEM_OPTIONS;
    }

    public List<ReferenceOption> getCurrentAdjustedTaxOptions() {
        return CURRENT_ADJUSTED_TAX_OPTIONS;
    }

    public List<ReferenceOption> getDeferredAdjustedTaxOptions() {
        return DEFERRED_ADJUSTED_TAX_OPTIONS;
    }

    public List<ReferenceOption> getCommonCountryCodes() {
        return COMMON_COUNTRY_CODES;
    }

    public List<ReferenceOption> getCommonCurrencyCodes() {
        return COMMON_CURRENCY_CODES;
    }

    private static ReferenceOption option(String code, String label) {
        return new ReferenceOption(code, label);
    }

    private static ReferenceOption option(String code, String label, String description) {
        return new ReferenceOption(code, label, description);
    }
}
