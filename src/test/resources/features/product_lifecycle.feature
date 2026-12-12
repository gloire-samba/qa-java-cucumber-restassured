@products @crud
Feature: Cycle de vie d'un produit (Création, Mise à jour et Suppression)
  En tant qu'administrateur du catalogue
  Je veux créer, modifier et supprimer des produits via l'API
  Afin de garantir l'intégrité des opérations d'écriture REST

  Background:
    Given l'API DummyJSON est disponible

  @regression
  Scenario: Créer un nouveau produit via POST /products/add
    When je crée un nouveau produit avec les données suivantes :
      | title    | Clavier Mécanique QA Pro |
      | category | accessories              |
      | price    | 129.99                   |
    Then le code de statut HTTP doit être 201
    And le champ entier JSON "$.id" doit être strictement positif
    And le champ JSON "$.title" doit valoir "Clavier Mécanique QA Pro"
    And le champ JSON "$.category" doit valoir "accessories"
    And le champ numérique JSON "$.price" doit valoir 129.99

  @regression
  Scenario: Mettre à jour un produit existant via PUT /products/1
    When je mets à jour le produit d'identifiant 1 avec le titre "Produit Mis à Jour QA" et le prix 89.50
    Then le code de statut HTTP doit être 200
    And le champ entier JSON "$.id" doit valoir 1
    And le champ JSON "$.title" doit valoir "Produit Mis à Jour QA"
    And le champ numérique JSON "$.price" doit valoir 89.50

  @regression
  Scenario: Supprimer un produit existant via DELETE /products/1
    When je supprime le produit d'identifiant 1
    Then le code de statut HTTP doit être 200
    And le champ entier JSON "$.id" doit valoir 1
    And le champ booléen JSON "$.isDeleted" doit valoir true
    And le champ JSON "$.deletedOn" ne doit pas être vide