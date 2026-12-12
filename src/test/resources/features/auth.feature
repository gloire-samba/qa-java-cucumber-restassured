@auth
Feature: Authentification JWT et contrôle d'accès
  En tant qu'utilisateur de la plateforme e-commerce
  Je veux m'authentifier par jeton JWT pour accéder à mon profil
  Afin de sécuriser les endpoints protégés contre les accès non autorisés

  Background:
    Given l'API DummyJSON est disponible

  @smoke
  Scenario: Authentification réussie avec des identifiants valides
    When je m'authentifie avec l'utilisateur "emilys" et le mot de passe "emilyspass"
    Then le code de statut HTTP doit être 200
    And le champ JSON "$.username" doit valoir "emilys"
    And le champ JSON "$.accessToken" ne doit pas être vide
    And le champ JSON "$.refreshToken" ne doit pas être vide
    And le temps de réponse doit être inférieur à 3000 millisecondes

  @security
  Scenario: Consultation du profil protégé /auth/me avec un jeton Bearer valide
    Given je suis authentifié en tant que "emilys" avec le mot de passe "emilyspass"
    When je consulte mon profil protégé avec mon jeton JWT
    Then le code de statut HTTP doit être 200
    And le champ JSON "$.username" doit valoir "emilys"
    And le champ JSON "$.email" doit valoir "emily.johnson@x.dummyjson.com"

  @negative
  Scenario Outline: Refus d'authentification pour des identifiants invalides (<cas>)
    When je m'authentifie avec l'utilisateur "<username>" et le mot de passe "<password>"
    Then le code de statut HTTP doit être 400
    And le champ JSON "$.message" ne doit pas être vide

    Examples:
      | cas                    | username        | password         |
      | mauvais mot de passe   | emilys          | mauvais_password |
      | utilisateur inexistant | inconnu_qa_user | emilyspass       |
      | identifiants vides     |                 |                  |

  @security @negative
  Scenario: Accès refusé à /auth/me sans en-tête Authorization
    When je consulte le profil protégé sans jeton d'authentification
    Then le code de statut HTTP doit être 401
    And le champ JSON "$.message" ne doit pas être vide

  @security @negative
  Scenario: Accès refusé à /auth/me avec un jeton JWT falsifié
    When je consulte le profil protégé avec le jeton invalide "faux.token.jwt.invalide"
    Then le code de statut HTTP doit être 401
    And le champ JSON "$.message" ne doit pas être vide