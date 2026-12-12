@carts
Feature: Gestion du panier et vérification des calculs financiers
  En tant que client de la boutique e-commerce
  Je veux ajouter plusieurs articles à mon panier
  Afin de vérifier la cohérence des montants, remises et règles de validation

  Background:
    Given l'API DummyJSON est disponible

  @smoke @contract @regression
  Scenario: Créer un panier multi-articles et valider le contrat et les calculs métier
    When je crée un panier pour l'utilisateur 1 avec les articles suivants :
      | id | quantity |
      | 1  | 2        |
      | 2  | 1        |
    Then le code de statut HTTP doit être 201
    And la réponse doit respecter le schéma JSON "schemas/cart-schema.json"
    And le champ entier JSON "$.userId" doit valoir 1
    And le champ entier JSON "$.totalProducts" doit valoir 2
    And le champ entier JSON "$.totalQuantity" doit valoir 3
    And les totaux et quantités du panier doivent être mathématiquement cohérents

  @negative
  Scenario: Refuser la création d'un panier pour un utilisateur inexistant
    When je crée un panier pour l'utilisateur 999999 avec les articles suivants :
      | id | quantity |
      | 1  | 1        |
    Then le code de statut HTTP doit être 404
    And le champ JSON "$.message" ne doit pas être vide

  @negative
  Scenario: Refuser la création d'un panier sans aucun article
    When je tente de créer un panier vide pour l'utilisateur 1
    Then le code de statut HTTP doit être 400
    And le champ JSON "$.message" ne doit pas être vide