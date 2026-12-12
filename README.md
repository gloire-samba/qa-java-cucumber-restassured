# QA Automation BDD — Java, Cucumber 7, REST Assured 7 & JUnit 5

[![Java BDD API Tests](https://github.com/gloire-samba/qa-java-cucumber-restassured/actions/workflows/bdd-tests.yml/badge.svg)](https://github.com/gloire-samba/qa-java-cucumber-restassured/actions/workflows/bdd-tests.yml)

Framework d'automatisation de tests API en approche **BDD (*Behavior-Driven Development*)** ciblant l'API e-commerce [DummyJSON](https://dummyjson.com).

Les spécifications fonctionnelles sont rédigées en **Gherkin** (documentation vivante lisible par les métiers) et exécutées sur **JUnit 5 Platform** avec **REST Assured 7** (`json-path-jayway` 100 % Java) et **validation stricte de schémas JSON**.

---

## Points clés d'architecture QA Entreprise

* **Injection de dépendances sans état global (`cucumber-picocontainer`)** : `ScenarioContext` et `ApiClient` sont instanciés à neuf pour chaque scénario et injectés par constructeur dans les *Step Definitions* et *Hooks* (zéro variable `static`, isolation garantie).
* **Couche client HTTP centralisée (`ApiClient`)** : encapsule `RequestSpecBuilder`, les en-têtes JSON, l'authentification `Authorization: Bearer <jwt>` et l'enregistrement de la dernière `Response` dans le contexte.
* **Diagnostic automatique sur échec (`Hooks.java`)** : un hook `@After` joint automatiquement le code HTTP, la latence et le corps JSON formaté de la dernière réponse dans le rapport HTML Cucumber dès qu'un scénario échoue.
* **Contract Testing par JSON Schema (`json-schema-validator`)** : validation structurelle complète des réponses `/products/{id}`, `/products` et `/carts/add` via des schémas dédiés dans `src/test/resources/schemas/`.
* **Data-Driven BDD** : utilisation de `Scenario Outline` + `Examples` (matrice d'identifiants invalides), `DataTable` clé/valeur (pagination/tri) et `DataTable` multi-colonnes (composition de paniers).
* **Vérifications algorithmiques (zéro donnée fragile codée en dur)** : contrôle mathématique du tri croissant des prix et vérification dynamique des sous-totaux, quantités et remises de panier.
* **CI/CD GitHub Actions** : build Maven reproductible sur Java 21 LTS avec cache `.m2`, déclenchement manuel paramétrable par tags Cucumber (`@smoke`, `@security`, `@contract`, etc.) et archivage des rapports HTML/JSON en artefacts.

---

## Structure du projet

```text
qa-java-cucumber-restassured/
├── .github/workflows/
│   └── bdd-tests.yml                            # Pipeline CI/CD Maven + filtrage tags + rapports
├── src/test/
│   ├── java/com/qa/bdd/
│   │   ├── client/ApiClient.java                # Client REST Assured centralisé (RequestSpecification)
│   │   ├── context/ScenarioContext.java         # État partagé par scénario (PicoContainer)
│   │   ├── hooks/Hooks.java                     # Hook @After : pièce jointe HTTP en cas d'échec
│   │   ├── runner/RunCucumberTest.java          # Runner JUnit 5 @Suite (@SelectPackages)
│   │   └── steps/
│   │       ├── CommonSteps.java                 # Steps transverses (HTTP, JSONPath, Schémas, SLA)
│   │       ├── AuthSteps.java                   # Authentification JWT & profil protégé /auth/me
│   │       ├── ProductSteps.java                # Catalogue, pagination, tri, recherche et CRUD
│   │       └── CartSteps.java                   # Paniers multi-articles & calculs financiers
│   └── resources/
│       ├── features/
│       │   ├── healthcheck.feature              # Smoke test GET /test
│       │   ├── auth.feature                     # JWT valide, /auth/me, Scenario Outline 400 & 401
│       │   ├── products.feature                 # Détail, pagination/tri DataTable, recherche & 404
│       │   ├── product_lifecycle.feature        # Mutations POST, PUT et DELETE produit
│       │   └── carts.feature                    # Panier multi-articles, cohérence calculs, 400/404
│       ├── schemas/
│       │   ├── product-schema.json              # Contrat JSON d'un produit
│       │   ├── product-list-schema.json         # Contrat JSON d'une liste paginée
│       │   └── cart-schema.json                 # Contrat JSON d'un panier
│       └── junit-platform.properties            # Configuration glue & rapports HTML/JSON Cucumber
└── pom.xml