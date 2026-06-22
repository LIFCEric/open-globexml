<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Open GloBeXML est une initiative open source indépendante destinée à faciliter la préparation technique des déclarations GIR / 2259-SD au format XML/GZIP.">
    <title>Open GloBeXML - Projet open source GIR / 2259-SD</title>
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
            --color-warning: #8a5a00;
            --color-warning-bg: #fff8e6;
            --shadow-soft: 0 18px 45px rgba(23, 32, 51, 0.08);
        }

        * {
            box-sizing: border-box;
        }

        html {
            scroll-behavior: smooth;
        }

        body {
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            color: var(--color-ink);
            background:
                linear-gradient(135deg, rgba(36, 87, 197, 0.08), transparent 38%),
                linear-gradient(315deg, rgba(31, 138, 112, 0.08), transparent 42%),
                var(--color-page);
        }

        a {
            color: var(--color-primary-dark);
        }

        .page {
            min-height: 100vh;
        }

        .topbar {
            position: sticky;
            top: 0;
            z-index: 10;
            border-bottom: 1px solid rgba(216, 221, 232, 0.88);
            background: rgba(255, 255, 255, 0.92);
            backdrop-filter: blur(12px);
        }

        .topbar-inner,
        .main,
        .footer-inner {
            width: min(1120px, calc(100% - 32px));
            margin: 0 auto;
        }

        .topbar-inner {
            display: flex;
            min-height: 66px;
            align-items: center;
            justify-content: space-between;
            gap: 20px;
        }

        .brand {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            color: var(--color-ink);
            font-weight: 800;
            text-decoration: none;
        }

        .brand-mark {
            display: inline-flex;
            width: 34px;
            height: 34px;
            align-items: center;
            justify-content: center;
            border-radius: 10px;
            color: #ffffff;
            background: var(--color-primary);
            font-size: 0.95rem;
        }

        .nav {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            justify-content: flex-end;
            gap: 14px;
            font-size: 0.94rem;
        }

        .nav a {
            color: var(--color-muted);
            text-decoration: none;
        }

        .nav a:hover,
        .nav a:focus {
            color: var(--color-primary-dark);
        }

        .main {
            padding: 54px 0 42px;
        }

        .hero {
            display: grid;
            grid-template-columns: minmax(0, 1.18fr) minmax(280px, 0.82fr);
            gap: 40px;
            align-items: center;
            padding: 46px;
            border: 1px solid rgba(216, 221, 232, 0.9);
            border-radius: 14px;
            background: rgba(255, 255, 255, 0.9);
            box-shadow: var(--shadow-soft);
        }

        .eyebrow {
            margin: 0 0 14px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 800;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        h1,
        h2,
        h3 {
            color: var(--color-ink);
        }

        h1 {
            margin: 0;
            font-size: clamp(2.25rem, 5vw, 4.5rem);
            line-height: 1;
            letter-spacing: -0.035em;
        }

        h2 {
            margin: 0 0 16px;
            font-size: clamp(1.7rem, 3vw, 2.35rem);
            letter-spacing: -0.02em;
        }

        h3 {
            margin: 0 0 10px;
            font-size: 1.12rem;
        }

        .tagline {
            max-width: 720px;
            margin: 20px 0 0;
            color: var(--color-primary-dark);
            font-size: clamp(1.24rem, 2.4vw, 1.78rem);
            font-weight: 800;
            line-height: 1.28;
        }

        .intro,
        .section-lead,
        .card p,
        .panel p,
        .notice p,
        .footer p,
        .list li {
            color: var(--color-muted);
            line-height: 1.68;
        }

        .intro {
            max-width: 720px;
            margin: 18px 0 0;
            font-size: 1.04rem;
        }

        .actions {
            display: flex;
            flex-wrap: wrap;
            gap: 14px;
            margin-top: 30px;
        }

        .button {
            display: inline-flex;
            min-height: 46px;
            align-items: center;
            justify-content: center;
            padding: 0 18px;
            border: 1px solid transparent;
            border-radius: 8px;
            font-size: 0.97rem;
            font-weight: 800;
            line-height: 1.2;
            text-decoration: none;
            transition: background-color 160ms ease, border-color 160ms ease, color 160ms ease, transform 160ms ease;
        }

        .button:hover,
        .button:focus {
            transform: translateY(-1px);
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

        .status-panel {
            border-left: 4px solid var(--color-accent);
            border-radius: 12px;
            padding: 28px;
            background: #f9fbff;
        }

        .status-panel h2 {
            margin: 0 0 12px;
            font-size: 1.12rem;
        }

        .status-list {
            display: grid;
            gap: 12px;
            margin: 18px 0 0;
            padding: 0;
            list-style: none;
        }

        .status-list li {
            padding: 12px 14px;
            border: 1px solid var(--color-line);
            border-radius: 10px;
            background: #ffffff;
            color: var(--color-muted);
            line-height: 1.45;
        }

        .section {
            margin-top: 34px;
            padding: 34px;
            border: 1px solid rgba(216, 221, 232, 0.92);
            border-radius: 14px;
            background: rgba(255, 255, 255, 0.9);
            box-shadow: 0 12px 34px rgba(23, 32, 51, 0.04);
        }

        .section-lead {
            max-width: 860px;
            margin: 0;
            font-size: 1.02rem;
        }

        .cards {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
            margin-top: 24px;
        }

        .cards.two {
            grid-template-columns: repeat(2, minmax(0, 1fr));
        }

        .card {
            min-height: 190px;
            padding: 24px;
            border: 1px solid var(--color-line);
            border-radius: 12px;
            background: var(--color-surface);
        }

        .card-number,
        .card-tag {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 16px;
            border-radius: 999px;
            font-weight: 800;
        }

        .card-number {
            width: 34px;
            height: 34px;
            color: #ffffff;
            background: var(--color-primary);
        }

        .card-tag {
            min-height: 30px;
            padding: 0 12px;
            color: var(--color-primary-dark);
            background: #eef4ff;
            font-size: 0.83rem;
        }

        .card p {
            margin: 0;
        }

        .split {
            display: grid;
            grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
            gap: 20px;
            margin-top: 24px;
        }

        .panel {
            padding: 24px;
            border: 1px solid var(--color-line);
            border-radius: 12px;
            background: #ffffff;
        }

        .panel h3 {
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .panel p {
            margin: 0;
        }

        .list {
            display: grid;
            gap: 10px;
            margin: 18px 0 0;
            padding-left: 20px;
        }

        .notice {
            margin-top: 24px;
            padding: 24px;
            border: 1px solid rgba(138, 90, 0, 0.28);
            border-radius: 12px;
            background: var(--color-warning-bg);
        }

        .notice h3 {
            color: var(--color-warning);
        }

        .notice p:last-child {
            margin-bottom: 0;
        }

        .reference-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 14px;
            margin-top: 22px;
        }

        .reference {
            padding: 18px;
            border: 1px solid var(--color-line);
            border-radius: 12px;
            background: #ffffff;
        }

        .reference strong {
            display: block;
            margin-bottom: 8px;
        }

        .reference span {
            color: var(--color-muted);
            line-height: 1.55;
        }

        .footer {
            border-top: 1px solid rgba(216, 221, 232, 0.92);
            background: rgba(255, 255, 255, 0.74);
        }

        .footer-inner {
            padding: 24px 0 34px;
        }

        .footer p {
            margin: 0;
            font-size: 0.9rem;
        }

        @media (max-width: 920px) {
            .topbar-inner {
                align-items: flex-start;
                flex-direction: column;
                padding: 14px 0;
            }

            .nav {
                justify-content: flex-start;
            }

            .hero,
            .split {
                grid-template-columns: 1fr;
            }

            .cards,
            .cards.two,
            .reference-grid {
                grid-template-columns: 1fr;
            }
        }

        @media (max-width: 560px) {
            .topbar-inner,
            .main,
            .footer-inner {
                width: min(100% - 24px, 1120px);
            }

            .main {
                padding-top: 26px;
            }

            .hero,
            .section {
                padding: 24px;
            }

            .card,
            .panel,
            .status-panel,
            .notice {
                padding: 20px;
            }

            .actions,
            .button {
                width: 100%;
            }
        }
    </style>
</head>
<body>
<div class="page">
    <header class="topbar" aria-label="Navigation principale">
        <div class="topbar-inner">
            <a class="brand" href="#top" aria-label="Accueil Open GloBeXML">
                <span class="brand-mark" aria-hidden="true">OG</span>
                <span>Open GloBeXML</span>
            </a>
            <nav class="nav" aria-label="Sections de la page">
                <a href="#objectif">Objectif</a>
                <a href="#fonctionnalites">Fonctionnalites</a>
                <a href="#limites">Limites</a>
                <a href="#opensource">Open source</a>
                <a href="#references">References</a>
            </nav>
        </div>
    </header>

    <main id="top" class="main">
        <section class="hero" aria-labelledby="page-title">
            <div>
                <p class="eyebrow">Pilier 2 / GIR XML / 2259-SD</p>
                <h1 id="page-title">Open GloBeXML</h1>
                <p class="tagline">
                    Une initiative open source pour faciliter la preparation technique des declarations GIR / 2259-SD au format XML/GZIP.
                </p>
                <p class="intro">
                    Open GloBeXML est un projet independant visant a aider les equipes fiscales, consolidation et IT a saisir, structurer, controler et exporter les donnees utiles a une declaration GloBE Information Return, dans un format exploitable par un environnement de depot conforme aux exigences techniques applicables.
                </p>

                <div class="actions" aria-label="Actions principales">
                    <a class="button button-primary" href="<%= request.getContextPath() %>/app">Ouvrir l'application</a>
                    <a class="button button-secondary" href="https://github.com/LIFCEric/open-globexml">Voir le depot GitHub</a>
                </div>
            </div>

            <aside class="status-panel" aria-label="Positionnement du projet">
                <h2>Positionnement</h2>
                <p>
                    Le projet se concentre sur l'outillage technique du fichier GIR : parcours de saisie, coherence applicative, validation XML et export compresse.
                </p>
                <ul class="status-list">
                    <li>Projet experimental et collaboratif.</li>
                    <li>Publication open source prevue pour permettre l'audit et la reutilisation.</li>
                    <li>Aucune certification officielle par une administration fiscale.</li>
                </ul>
            </aside>
        </section>

        <section id="objectif" class="section" aria-labelledby="objectif-title">
            <p class="eyebrow">Pourquoi ce projet ?</p>
            <h2 id="objectif-title">Clarifier et fiabiliser la preparation technique des fichiers GIR</h2>
            <p class="section-lead">
                La declaration d'informations Pilier 2 repose sur un fichier XML structure selon le schema GIR de l'OCDE et, pour un depot en France, sur des exigences nationales de constitution, de controle, de compression et de nommage. Open GloBeXML propose une interface de travail destinee a reduire la complexite technique du format XML sans se substituer a l'analyse fiscale.
            </p>

            <div class="cards">
                <article class="card">
                    <span class="card-number" aria-hidden="true">1</span>
                    <h3>Rendre le format accessible</h3>
                    <p>Transformer une structure XML dense en un parcours de saisie lisible, progressif et documente.</p>
                </article>
                <article class="card">
                    <span class="card-number" aria-hidden="true">2</span>
                    <h3>Limiter les rejets techniques</h3>
                    <p>Controler les donnees avant export, notamment les blocs obligatoires, les identifiants, les valeurs enumerees et la conformite XSD.</p>
                </article>
                <article class="card">
                    <span class="card-number" aria-hidden="true">3</span>
                    <h3>Partager une base commune</h3>
                    <p>Mettre a disposition un socle ouvert, auditable et ameliorable par les fiscalistes, developpeurs et editeurs concernes.</p>
                </article>
            </div>
        </section>

        <section id="fonctionnalites" class="section" aria-labelledby="features-title">
            <p class="eyebrow">Ce que fait l'application</p>
            <h2 id="features-title">Un outil d'aide a la preparation du fichier XML</h2>
            <p class="section-lead">
                Open GloBeXML accompagne le cycle de preparation technique : creation ou import d'un brouillon, navigation par sections GIR, controles de coherence, validation XSD, puis export du fichier XML compresse au format GZIP.
            </p>

            <div class="cards">
                <article class="card">
                    <span class="card-tag">Saisie</span>
                    <h3>Parcours guide</h3>
                    <p>Organisation des blocs MessageSpec, FilingInfo, GeneralSection, Summary, JurisdictionSection et UTPRAttribution dans un workflow applicatif.</p>
                </article>
                <article class="card">
                    <span class="card-tag">Controle</span>
                    <h3>Validation applicative</h3>
                    <p>Messages de validation par bloc, suggestions d'identifiants francais et verification des informations necessaires avant export.</p>
                </article>
                <article class="card">
                    <span class="card-tag">Export</span>
                    <h3>Generation XML/GZIP</h3>
                    <p>Production d'un XML GIR, validation contre le XSD integre, controle de taille avant compression et telechargement d'un fichier .xml.gz.</p>
                </article>
                <article class="card">
                    <span class="card-tag">Import</span>
                    <h3>Reprise d'un fichier existant</h3>
                    <p>Import d'un fichier XML ou GZIP afin de le controler, le relire et le transformer en brouillon modifiable dans la session.</p>
                </article>
                <article class="card">
                    <span class="card-tag">France</span>
                    <h3>Regles de depot francaises</h3>
                    <p>Aide au respect des attendus techniques francais, notamment les valeurs FR, les formats MessageRefId / DocRefId, les SIREN ou IDSP et la limite de 20 Mo.</p>
                </article>
                <article class="card">
                    <span class="card-tag">Documentation</span>
                    <h3>Base de connaissance</h3>
                    <p>Documentation du modele, des formulaires, des identifiants, du workflow applicatif et des choix de mapping avec le schema XSD.</p>
                </article>
            </div>
        </section>

        <section id="limites" class="section" aria-labelledby="limits-title">
            <p class="eyebrow">Ce que le projet ne fait pas</p>
            <h2 id="limits-title">Un outil technique, pas un conseil fiscal</h2>
            <div class="split">
                <div class="panel">
                    <h3>Open GloBeXML ne determine pas</h3>
                    <p>Le champ d'application du Pilier 2, l'assujettissement du groupe, les options fiscales a retenir, les montants declarables ou la correcte application des regles GloBE.</p>
                </div>
                <div class="panel">
                    <h3>Open GloBeXML ne garantit pas</h3>
                    <p>L'acceptation du fichier par une plateforme de depot, l'absence de controles metier bloquants ou la validation de la position fiscale de l'utilisateur.</p>
                </div>
            </div>

            <div class="notice" role="note" aria-labelledby="notice-title">
                <h3 id="notice-title">Avertissement important</h3>
                <p>
                    Open GloBeXML est une initiative independante. Le projet n'est ni developpe, ni valide, ni certifie par la DGFiP, l'OCDE ou une autre administration fiscale. L'utilisateur demeure seul responsable de la conformite, de l'exactitude et du depot de sa declaration.
                </p>
            </div>
        </section>

        <section id="opensource" class="section" aria-labelledby="opensource-title">
            <p class="eyebrow">Demarche open source</p>
            <h2 id="opensource-title">Publier pour permettre l'audit, la contribution et la maintenance</h2>
            <p class="section-lead">
                Le passage en open source a pour objectif de rendre le code auditable, de faciliter les retours d'experience et de permettre a la communaute d'ameliorer les controles, l'ergonomie, la documentation et la compatibilite avec les evolutions du schema GIR.
            </p>

            <ul class="list">
                <li>Le depot public a vocation a accueillir le code source, les tickets, les propositions d'amelioration et les versions publiees.</li>
                <li>Les contributions attendues portent principalement sur les controles, les aides de saisie, la documentation et les cas d'usage de depot.</li>
                <li>Les documents de reference OCDE et DGFiP doivent etre cites correctement et ne doivent pas etre presentes comme validant ou soutenant le projet.</li>
            </ul>
        </section>

        <section id="references" class="section" aria-labelledby="references-title">
            <p class="eyebrow">Cadre technique de reference</p>
            <h2 id="references-title">Sources et standards suivis</h2>
            <p class="section-lead">
                Open GloBeXML s'inscrit dans un environnement technique construit autour du schema GIR, du format XML, de la compression GZIP et des controles nationaux applicables aux fichiers de depot.
            </p>

            <div class="reference-grid">
                <div class="reference">
                    <strong>Schema GIR de l'OCDE</strong>
                    <span>Structure XML de reference de la GloBE Information Return et types XSD associes.</span>
                </div>
                <div class="reference">
                    <strong>Guide utilisateur DGFiP 2259-SD</strong>
                    <span>Exigences francaises de depot, controles, regles de nommage, compression et formats d'identifiants.</span>
                </div>
                <div class="reference">
                    <strong>Application Java / Tomcat</strong>
                    <span>Application web Java 17, packaging WAR, servlets Jakarta et vues JSP pour un deploiement serveur.</span>
                </div>
            </div>
        </section>
    </main>

    <footer class="footer">
        <div class="footer-inner">
            <p>
                Open GloBeXML - Projet independant et experimental. Les marques, guides et schemas cites appartiennent a leurs auteurs respectifs. Aucune mention de cette page ne doit etre interpretee comme une approbation officielle du projet par une administration fiscale ou par l'OCDE.
            </p>
        </div>
    </footer>
</div>
</body>
</html>
