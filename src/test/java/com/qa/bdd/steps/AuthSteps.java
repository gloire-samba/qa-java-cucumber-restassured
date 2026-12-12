package com.qa.bdd.steps;

import com.qa.bdd.client.ApiClient;
import com.qa.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.Map;

/**
 * Step Definitions dédiées à l'authentification JWT (/auth/login)
 * et à l'accès aux endpoints protégés (/auth/me).
 */
public class AuthSteps {

    private final ScenarioContext context;
    private final ApiClient apiClient;

    public AuthSteps(ScenarioContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @When("je m'authentifie avec l'utilisateur {string} et le mot de passe {string}")
    public void loginWithCredentials(String username, String password) {
        Map<String, Object> credentials = Map.of(
                "username", username,
                "password", password,
                "expiresInMins", 30
        );

        Response response = apiClient.post("/auth/login", credentials);

        // Si l'authentification réussit, on mémorise le JWT dans le contexte pour les steps suivants
        if (response.getStatusCode() == 200) {
            String token = response.path("$.accessToken");
            context.setAccessToken(token);
        }
    }

    @Given("je suis authentifié en tant que {string} avec le mot de passe {string}")
    public void authenticateAndAssertSuccess(String username, String password) {
        loginWithCredentials(username, password);
        context.getLastResponse()
                .then()
                .statusCode(200);
    }

    @When("je consulte mon profil protégé avec mon jeton JWT")
    public void getProtectedProfileWithValidToken() {
        apiClient.getWithBearerToken("/auth/me", context.getAccessToken());
    }

    @When("je consulte le profil protégé sans jeton d'authentification")
    public void getProtectedProfileWithoutToken() {
        apiClient.get("/auth/me");
    }

    @When("je consulte le profil protégé avec le jeton invalide {string}")
    public void getProtectedProfileWithInvalidToken(String invalidToken) {
        apiClient.getWithBearerToken("/auth/me", invalidToken);
    }
}