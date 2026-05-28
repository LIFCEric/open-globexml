# XSD / modele Java - mapping de premier niveau

## XSD inspectes

Fichiers presents dans `src/main/resources/xsd/` :

| Fichier | Namespace | Elements racines | ComplexTypes principaux |
| --- | --- | --- | --- |
| `GLOBEXML_v1.0.xsd` | `urn:oecd:ties:globe:v2` | `GLOBE_OECD` | `MessageSpec_Type`, `TIN_Type`, `GLOBEBody_Type`, `CorporateStructureType`, `ETRType`, `ID_Type`, `ExcludedUPE_ID_Type`, `FilingInfo`, `ETRComputationType`, `LowTaxJurisdictionType`, `InitialIntActivityType`, `GLOBETax`, `GeneralSectionType`, `JurisdictionSectionType`, `UTPRAttributionType`, `SummaryType`, `AdditionalDataPointType` |
| `oecdglobetypes_v5.0.xsd` | `urn:oecd:ties:globestf:v5` | aucun | `DocSpec_Type` |
| `isoglobetypes_v1.1.xsd` | `urn:oecd:ties:isoglobetypes:v1` | aucun | types ISO simples, notamment `CountryCode_Type`, `currCode_Type`, `LanguageCode_Type`, `MSCountryCode_Type` |

`GLOBEXML_v1.0.xsd` importe les types ISO et STF. Les codes XML enumeres sont volontairement conserves en `String` dans les modeles Java pour cette etape.

## Structure racine

`GLOBE_OECD` contient :

| Element / attribut | Obligatoire | Repetable | Mapping Java |
| --- | --- | --- | --- |
| `MessageSpec` | oui | non | `GlobeReturn.messageSpec`, `MessageSpec` |
| `GLOBEBody` | oui | oui | modele aplati dans `GlobeReturn` pour cette etape |
| attribut `version` | non | non | `GlobeReturn.version` |

`GLOBEBody_Type` contient :

| Element | Obligatoire | Repetable | Mapping Java |
| --- | --- | --- | --- |
| `FilingInfo` | oui | non | `FilingInfo` |
| `GeneralSection` | non | non | `GeneralSection` |
| `Summary` | non | oui | `List<Summary>` |
| `JurisdictionSection` | non | oui | `List<JurisdictionSection>` |
| `UTPRAttribution` | non | oui | `List<UTPRAttribution>` |

Chaque element declaratif de `GLOBEBody` est une extension de son type de base et ajoute un `DocSpec` obligatoire.

## Types reutilisables importants

| Type XSD | Role | Mapping Java |
| --- | --- | --- |
| `MessageSpec_Type` | en-tete technique du message | `MessageSpec` |
| `TIN_Type` | valeur TIN + attributs `issuedBy`, `unknown`, `TypeOfTIN` | `Tin` |
| `DocSpec_Type` | `DocTypeIndic`, `DocRefId`, `CorrDocRefId` | `DocSpec` |
| `ID_Type` | identification entite : `Name`, `ResCountryCode*`, `TIN*`, `Rules*`, `GlobeStatus*` | `EntityIdentification` |
| `FilingInfo` | declarant, periode et groupe | `FilingInfo`, `FilingEntity`, `AccountingInfo`, `ReportingPeriod` |
| `GeneralSectionType` | structure du groupe | `GeneralSection`, `Upe`, `ConstituentEntity`, `ExcludedEntity` |
| `SummaryType` | synthese par juridiction/sous-groupe | `Summary` |
| `JurisdictionSectionType` | donnees detaillees par juridiction | `JurisdictionSection` |
| `UTPRAttributionType` | attribution UTPR par juridiction | `UTPRAttribution`, `UtprAttributionLine` |
| `AdditionalDataPointType` | extension optionnelle des sections | `AdditionalDataPoint` |

## Obligations et repetitions notables

- `MessageSpec_Type` : obligatoires `TransmittingCountry`, `ReceivingCountry`, `MessageType`, `MessageRefId`, `MessageTypeIndic`, `ReportingPeriod`, `Timestamp`; optionnels `SendingEntityIN`, `Warning`, `Contact`.
- `FilingInfo` : obligatoires `FilingCE`, `AccountingInfo`, `Period`, `NameMNE`; optionnel `AdditionalInfo`.
- `FilingCE` : obligatoires `ResCountryCode`, `Name`, `TIN`, `Role`.
- `ID_Type` : `ResCountryCode`, `TIN`, `Rules`, `GlobeStatus` sont repetables et obligatoires au moins une fois.
- `GeneralSectionType` : `RecJurCode` est repetable et obligatoire; `CorporateStructure` est obligatoire; `UPE` est obligatoire et repetable; `CE`, `ExcludedEntity`, `AdditionalDataPoint` sont optionnels et repetables.
- `SummaryType` : `RecJurCode` est obligatoire et repetable; `Jurisdiction` est obligatoire; `JurWithTaxingRights`, `SafeHarbour`, `AdditionalDataPoint` sont optionnels et repetables.
- `JurisdictionSectionType` : `RecJurCode`, `Jurisdiction`, `GLoBETax` sont obligatoires; `JurWithTaxingRights` et `AdditionalDataPoint` sont optionnels et repetables.
- `UTPRAttributionType` : `RecJurCode` et `Attribution` sont obligatoires; `Attribution` est repetable; `AdditionalDataPoint` est optionnel et repetable.
- `AdditionalDataPointType` : tous les sous-elements (`Description`, `Amount`, `Percentage`, `Text`, `Boolean`) sont optionnels dans le XSD.

## Choices XML importants

Choices identifies dans `GLOBEXML_v1.0.xsd` :

| Contexte | Alternatives |
| --- | --- |
| `CorporateStructure/UPE` | `ExcludedUPE` ou `OtherUPE` |
| `QIIR/Exception/ExceptionRule` | `Art2.1.3` ou `Art2.1.5` |
| `UPEAdjustments/Reductions` | `Amount` ou `Exception` |
| `IdentificationOfOwners` | `IndOwners` ou `EntityOwner` |
| ajustement `Art6.3.4` | `Art6.3.4.c.i` ou `Art6.3.4.c.ii` |
| `JurOfOwners` | `ResCountryCode`, `UPE` ou `NotApplicable` |
| `LowTaxJurisdiction/UTPR` | `UTPRSafeHarbour` ou `UTPRCalculation` |

Le modele Java ne represente pas encore tous ces choix. `Upe` porte un `@XsdChoiceMapping` pour le choix `ExcludedUPE` / `OtherUPE`. Les autres choix restent a modeliser plus tard.

## Annotations ajoutees

Package cree : `fr.openglobexml.model.annotation`.

- `@XsdElementMapping`
- `@XsdAttributeMapping`
- `@XsdTypeMapping`
- `@XsdChoiceMapping`

Ces annotations sont simples, disponibles au runtime, et ne dependent d'aucune bibliotheque externe.

## Mapping modele Java

| Classe | Statut | Notes |
| --- | --- | --- |
| `GlobeReturn` | valide premier niveau | mappe `GLOBE_OECD`; `GLOBEBody` reste aplati; `UTPRAttribution` est maintenant une liste avec accesseurs legacy mono-section |
| `MessageSpec` | valide premier niveau | types date en `LocalDate` et `LocalDateTime`; `SendingEntityIN` ajoute comme optionnel |
| `FilingInfo` | valide premier niveau | `DocSpec` ajoute; `FilingCE`, `AccountingInfo`, `Period`, `NameMNE` mappes |
| `FilingEntity` | valide premier niveau | `TIN` remplace par `Tin` en interne, avec anciens accesseurs `String` conserves |
| `AccountingInfo` | valide premier niveau | `CFSofUPE`, `FAS`, `Currency` mappes |
| `ReportingPeriod` | valide premier niveau | `Start` et `End` en `LocalDate` |
| `GeneralSection` | partiel controle | `RecJurCode`, `UPE`, `CE`, `ExcludedEntity`, `AdditionalDataPoint`, `DocSpec` mappes; `CorporateStructure` reste aplati |
| `EntityIdentification` | valide pour `ID_Type`, partiel pour `ExcludedUPE_ID_Type` | `TIN` devient `List<Tin>`; TODO car `ExcludedUPE_ID_Type` rend certains champs optionnels |
| `Tin` | valide premier niveau | valeur simple + attributs `issuedBy`, `unknown`, `TypeOfTIN` |
| `DocSpec` | valide premier niveau | `DocTypeIndic`, `DocRefId`, `CorrDocRefId`; attention a la casse XSD `DocRefId` |
| `Summary` | partiel controle | recouvre les champs principaux; sous-groupes et juridictions avec droits taxants restent simplifies |
| `JurisdictionSection` | partiel controle | `DocSpec`, `RecJurCode`, `Jurisdiction`, `LocalCurrency`, `AdditionalDataPoint` ajoutes; `GLoBETax` et `LowTaxJurisdiction` restent simplifies |
| `UTPRAttribution` | valide premier niveau | `DocSpec`, `RecJurCode`, `Attribution`, `AdditionalDataPoint` mappes |
| `UtprAttributionLine` | valide premier niveau | champs obligatoires XSD ajoutes (`UTPRTopUpTaxCarryForward`, `AddCashTaxExpense`, `UTPRTopUpTaxCarriedForward`) |
| `AdditionalDataPoint` | valide premier niveau | montants et pourcentages en `BigDecimal`; `isComplete()` exige au moins une valeur utile bien que le XSD permette techniquement un point vide |

## Methodes `isComplete()`

Les methodes ont ete ajustees pour ne pas rendre obligatoires les sections que `GLOBEBody_Type` declare optionnelles (`GeneralSection`, `Summary`, `JurisdictionSection`, `UTPRAttribution`).

Quand une section est presente, les obligations structurelles principales sont controlees : `DocSpec`, codes juridiction destinataires, objets obligatoires et listes requises. Certains controles restent plus simples que le XSD complet, en particulier pour `GLoBETax`, les choix imbriques et les sous-groupes.

## Mappings incertains ou volontairement partiels

- Pas encore de classe dediee `GLOBEBody`; le modele reste aplati dans `GlobeReturn`.
- `CorporateStructureType` est aplati dans `GeneralSection`; les `OwnershipChange` sont actuellement au niveau section alors que le XSD les place sous `CE`.
- `Summary/Subgroup` et `JurisdictionSection/JurWithTaxingRights/Subgroup` sont repetables dans le XSD mais restent representes par des champs simples.
- `GLoBETax`, `ETRType`, `ETRComputationType` et `LowTaxJurisdictionType` ne sont pas encore modelises en detail.
- Plusieurs `<choice>` profonds ne sont pas encore representes en Java.

## Prochaines etapes recommandees

1. Introduire une classe `GloBEBody` si le projet doit gerer plusieurs bodies dans un meme fichier.
2. Modeliser `CorporateStructureType` avec des objets imbriques pour `UPE`, `CE`, `Ownership`, `OwnershipChange` et les choix XML.
3. Remplacer les champs simples `subgroupTin` par `Tin` dans `Summary` et `JurisdictionSection` lorsque les sous-groupes seront modelises comme listes.
4. Ajouter une validation dediee XSD-first distincte de la notion metier `isComplete()`.
5. Utiliser `ModelMappingInspector` pour alimenter une future page technique de diagnostic.
