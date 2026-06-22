# Ressources tierces et redistribution

Ce document recense les ressources externes utiles au projet Open GloBeXML et fixe les precautions a respecter avant publication open source.

## Principe retenu

Le depot doit contenir uniquement ce qui est necessaire au fonctionnement et a l'audit du code source.

- Les schemas XSD techniques necessaires a la validation XML sont conserves dans `src/main/resources/xsd/`, car ils sont publics et mis a disposition par l'OCDE comme ressources techniques du standard GIR.
- Les guides utilisateurs, formulaires, annexes, supports PDF et autres documents volumineux de reference ne doivent pas etre republies dans le depot, sauf autorisation claire et necessite documentee.
- Les documents officiels doivent etre cites par leur titre, leur auteur, leur version et leur source officielle, sans utiliser de logo ni laisser entendre une approbation officielle du projet.

## Decision relative aux XSD OCDE

La decision du projet est de conserver les XSD OCDE embarques, car l'application en a besoin pour effectuer la validation XML locale et parce que ces schemas sont publics et mis a disposition par l'OCDE.

Cette conservation ne transforme pas les XSD en code propre Open GloBeXML : ils restent des ressources techniques tierces. Leurs mentions d'origine doivent etre preservees et toute mise a jour doit etre tracee.

## Schemas actuellement embarques

Les fichiers suivants sont necessaires au service `GlobeXmlValidationService`, qui charge les schemas depuis le classpath `xsd/` pour valider le XML genere :

- `src/main/resources/xsd/GLOBEXML_v1.0.xsd`
- `src/main/resources/xsd/oecdglobetypes_v5.0.xsd`
- `src/main/resources/xsd/isoglobetypes_v1.1.xsd`

Ces schemas sont traites comme des ressources techniques tierces. Ils ne doivent pas etre modifies sans traçabilite. En cas de mise a jour, conserver le nom de version officiel ou documenter le changement dans le changelog.

## Documents a ne pas republier dans le depot

Les documents suivants peuvent etre cites dans la documentation, mais ne doivent pas etre ajoutes au depot sans verification prealable de leur licence et de l'interet reel de les redistribuer :

- guide utilisateur OCDE du schema XML GIR ;
- guide utilisateur DGFiP 2259-SD ;
- annexes DGFiP de description des balises, maquettes et controles ;
- formulaires PDF ou maquettes officielles ;
- captures d'ecran de plateformes de depot ;
- logos, visuels institutionnels, couvertures et identites graphiques.

## Mentions minimales conseillees

Lorsque la documentation du projet renvoie aux ressources officielles, utiliser une formulation de ce type :

> Open GloBeXML s'appuie sur les standards techniques GIR publies par l'OCDE et sur les exigences nationales applicables au depot francais de la declaration 2259-SD. Le projet est independant et n'est ni developpe, ni valide, ni certifie par l'OCDE, la DGFiP ou une autre administration fiscale.

## Points de vigilance avant publication publique

- Verifier que les fichiers XSD embarques correspondent exactement a la version attendue par l'application.
- Ne pas ajouter de PDF officiels dans le depot public.
- Ne pas utiliser de logo OCDE, DGFiP, impots.gouv.fr ou autre marque institutionnelle.
- Ne pas presenter le projet comme une adaptation officielle ou un outil certifie.
- Conserver une page de documentation permettant aux utilisateurs d'obtenir eux-memes les documents officiels depuis les sources institutionnelles.
