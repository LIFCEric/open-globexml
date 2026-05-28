<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Open GloBeXML</title>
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
            --shadow-soft: 0 18px 45px rgba(23, 32, 51, 0.08);
        }

        * {
            box-sizing: border-box;
        }

        body {
            min-height: 100vh;
            margin: 0;
            font-family: Arial, Helvetica, sans-serif;
            color: var(--color-ink);
            background:
                linear-gradient(135deg, rgba(36, 87, 197, 0.08), transparent 38%),
                linear-gradient(315deg, rgba(31, 138, 112, 0.08), transparent 42%),
                var(--color-page);
        }

        .page {
            display: flex;
            min-height: 100vh;
            flex-direction: column;
        }

        .main {
            width: min(1120px, calc(100% - 32px));
            margin: 0 auto;
            padding: 56px 0 28px;
            flex: 1;
        }

        .hero {
            display: grid;
            grid-template-columns: minmax(0, 1.15fr) minmax(280px, 0.85fr);
            gap: 40px;
            align-items: center;
            padding: 44px;
            border: 1px solid rgba(216, 221, 232, 0.9);
            border-radius: 8px;
            background: rgba(255, 255, 255, 0.86);
            box-shadow: var(--shadow-soft);
        }

        .eyebrow {
            margin: 0 0 14px;
            color: var(--color-accent);
            font-size: 0.78rem;
            font-weight: 700;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        h1 {
            margin: 0;
            font-size: clamp(2.35rem, 5vw, 4.4rem);
            line-height: 1;
            letter-spacing: 0;
        }

        .tagline {
            max-width: 680px;
            margin: 18px 0 0;
            color: var(--color-primary-dark);
            font-size: clamp(1.25rem, 2.4vw, 1.75rem);
            font-weight: 700;
            line-height: 1.28;
        }

        .intro {
            max-width: 680px;
            margin: 18px 0 0;
            color: var(--color-muted);
            font-size: 1.03rem;
            line-height: 1.7;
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
            border-radius: 6px;
            font-size: 0.97rem;
            font-weight: 700;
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
            border-radius: 8px;
            padding: 28px;
            background: #f9fbff;
        }

        .status-panel h2 {
            margin: 0 0 12px;
            font-size: 1.08rem;
        }

        .status-panel p {
            margin: 0;
            color: var(--color-muted);
            line-height: 1.65;
        }

        .cards {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
            margin-top: 28px;
        }

        .card {
            min-height: 180px;
            padding: 24px;
            border: 1px solid var(--color-line);
            border-radius: 8px;
            background: var(--color-surface);
        }

        .card-number {
            display: inline-flex;
            width: 34px;
            height: 34px;
            align-items: center;
            justify-content: center;
            margin-bottom: 18px;
            border-radius: 50%;
            color: #ffffff;
            background: var(--color-primary);
            font-weight: 700;
        }

        .card h2 {
            margin: 0 0 10px;
            font-size: 1.18rem;
        }

        .card p {
            margin: 0;
            color: var(--color-muted);
            line-height: 1.6;
        }

        .footer {
            width: min(1120px, calc(100% - 32px));
            margin: 0 auto;
            padding: 18px 0 28px;
            color: #7c8798;
            font-size: 0.88rem;
            text-align: center;
        }

        @media (max-width: 860px) {
            .main {
                padding-top: 28px;
            }

            .hero {
                grid-template-columns: 1fr;
                padding: 30px;
            }

            .cards {
                grid-template-columns: 1fr;
            }
        }

        @media (max-width: 520px) {
            .main,
            .footer {
                width: min(100% - 24px, 1120px);
            }

            .hero,
            .card,
            .status-panel {
                padding: 22px;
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
    <main class="main">
        <section class="hero" aria-labelledby="page-title">
            <div>
                <p class="eyebrow">Pilier 2 / GIR XML</p>
                <h1 id="page-title">Open GloBeXML</h1>
                <p class="tagline">Préparer, contrôler et générer vos déclarations GloBE XML</p>
                <p class="intro">
                    Open GloBeXML accompagne les équipes fiscales dans la préparation structurée
                    d'une déclaration GloBE Information Return, avec un parcours pensé pour
                    fiabiliser les données avant la génération du fichier XML.
                </p>

                <!-- Les liens seront raccordés aux futurs contrôleurs ou servlets. -->
                <div class="actions" aria-label="Actions principales">
                    <a class="button button-primary" href="<%= request.getContextPath() %>/app">Ouvrir l'application</a>
                    <!-- <a class="button button-primary" href="#">Commencer une déclaration</a> -->
                    <!-- <a class="button button-secondary" href="#">Importer un XML existant</a> -->
                </div>
            </div>

            <aside class="status-panel" aria-label="Objectif de l'application">
                <h2>Une base claire pour construire la déclaration</h2>
                <p>
                    Centralisez la saisie, contrôlez la conformité XML et préparez un export GIR
                    exploitable dans un environnement Java/Tomcat.
                </p>
            </aside>
        </section>

        <section class="cards" aria-label="Fonctionnalités">
            <article class="card">
                <span class="card-number" aria-hidden="true">1</span>
                <h2>Saisie guidée</h2>
                <p>Organiser les informations déclaratives dans un parcours progressif et lisible.</p>
            </article>

            <article class="card">
                <span class="card-number" aria-hidden="true">2</span>
                <h2>Validation XML</h2>
                <p>Contrôler la cohérence des données et préparer les vérifications de schéma.</p>
            </article>

            <article class="card">
                <span class="card-number" aria-hidden="true">3</span>
                <h2>Génération du fichier GIR</h2>
                <p>Produire un fichier XML structuré pour la déclaration GloBE Information Return.</p>
            </article>
        </section>
    </main>

    <footer class="footer">
        Prototype interne – Pilier 2 / GIR XML.
    </footer>
</div>
</body>
</html>
