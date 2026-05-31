# Regles de modification Open GloBEXML

- Ne pas modifier plusieurs sections fonctionnelles dans le meme changement sans necessite.
- Ne pas renommer les attributs name, id ou data-* sans demande explicite.
- Ne pas deplacer la logique metier dans les JSP ou JSPF.
- Les JSP/JSPF doivent rester dediees a l'affichage.
- La generation XML doit rester dans les classes Java dediees.
- Les regles DGFiP et OCDE doivent rester dans des services ou validateurs Java.
- Toute modification de generation XML doit etre accompagnee d'un test ou d'une verification.
- Respecter le decoupage fonctionnel :
  - FilingInfo
  - GeneralSection
  - Summary
  - JurisdictionSection
  - UTPRAttribution
- Ne pas introduire de dependance externe sans justification.
- Preserver la compatibilite Tomcat/JSP existante.
