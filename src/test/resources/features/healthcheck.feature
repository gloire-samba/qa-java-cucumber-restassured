Feature: Disponibilité du service API DummyJSON
  En tant qu'ingénieur QA
  Je veux vérifier que l'API cible répond correctement
  Afin de valider l'environnement avant d'exécuter les scénarios métier

  @smoke
  Scenario: Vérifier le endpoint de santé GET /test
    Given l'API DummyJSON est disponible
    When j'envoie une requête GET sur "/test"
    Then le code de statut HTTP doit être 200
    And le champ JSON "$.status" doit valoir "ok"
    And le champ JSON "$.method" doit valoir "GET"