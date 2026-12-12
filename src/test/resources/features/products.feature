@products
Feature: Catalogue Produits, Pagination, Tri et Contrats JSON
  En tant que client de la boutique e-commerce
  Je veux consulter, paginer, trier et rechercher les produits du catalogue
  Afin de vérifier la fiabilité des données et le respect des contrats d'API

  Background:
    Given l'API DummyJSON est disponible

  @smoke @contract
  Scenario: Consulter un produit existant et valider strictement son contrat JSON
    When je consulte le détail du produit d'identifiant 1
    Then le code de statut HTTP doit être 200
    And le champ entier JSON "$.id" doit valoir 1
    And la réponse doit respecter le schéma JSON "schemas/product-schema.json"

  @contract @regression
  Scenario: Paginer et trier le catalogue produits par prix croissant via DataTable
    When je récupère le catalogue produits avec les paramètres suivants :
      | limit  | 5     |
      | skip   | 10    |
      | sortBy | price |
      | order  | asc   |
    Then le code de statut HTTP doit être 200
    And la réponse doit respecter le schéma JSON "schemas/product-list-schema.json"
    And la liste JSON "$.products" doit contenir exactement 5 éléments
    And le champ entier JSON "$.limit" doit valoir 5
    And le champ entier JSON "$.skip" doit valoir 10
    And les prix des produits retournés doivent être triés par ordre croissant

  @regression
  Scenario: Rechercher des produits avec un mot-clé valide retourne des résultats pertinents
    When je recherche des produits avec le mot-clé "phone"
    Then le code de statut HTTP doit être 200
    And la réponse doit respecter le schéma JSON "schemas/product-list-schema.json"
    And la liste JSON "$.products" doit contenir au moins 1 élément(s)
    And au moins un produit retourné doit correspondre au mot-clé "phone"

  @negative
  Scenario: Rechercher un mot-clé inexistant retourne une liste vide
    When je recherche des produits avec le mot-clé "ProduitInexistantQA99999"
    Then le code de statut HTTP doit être 200
    And la réponse doit respecter le schéma JSON "schemas/product-list-schema.json"
    And la liste JSON "$.products" doit contenir exactement 0 éléments
    And le champ entier JSON "$.total" doit valoir 0

  @negative
  Scenario: Consulter un produit d'identifiant inexistant retourne 404 Not Found
    When je consulte le détail du produit d'identifiant 999999
    Then le code de statut HTTP doit être 404
    And le champ JSON "$.message" ne doit pas être vide