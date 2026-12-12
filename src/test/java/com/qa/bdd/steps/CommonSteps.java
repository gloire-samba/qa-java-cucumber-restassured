package com.qa.bdd.steps;

import com.qa.bdd.client.ApiClient;
import com.qa.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;

/**
 * Steps transverses réutilisables dans tous les fichiers .feature
 * (configuration de base, appels simples et assertions HTTP/JSONPath/Schéma génériques).
 */
public class CommonSteps {

    private final ScenarioContext context;
    private final ApiClient apiClient;

    public CommonSteps(ScenarioContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @Given("l'API DummyJSON est disponible")
    public void apiIsConfigured() {
        context.setBaseUri("https://dummyjson.com");
    }

    @When("j'envoie une requête GET sur {string}")
    public void sendGetRequest(String endpoint) {
        apiClient.get(endpoint);
    }

    @Then("le code de statut HTTP doit être {int}")
    public void verifyStatusCode(int expectedStatusCode) {
        context.getLastResponse()
                .then()
                .statusCode(expectedStatusCode);
    }

    @Then("le champ JSON {string} doit valoir {string}")
    public void verifyJsonFieldEqualsString(String jsonPath, String expectedValue) {
        context.getLastResponse()
                .then()
                .body(jsonPath, equalTo(expectedValue));
    }

    @Then("le champ entier JSON {string} doit valoir {int}")
    public void verifyJsonFieldEqualsInt(String jsonPath, int expectedValue) {
        context.getLastResponse()
                .then()
                .body(jsonPath, equalTo(expectedValue));
    }

    @Then("le champ entier JSON {string} doit être strictement positif")
    public void verifyJsonFieldPositiveInt(String jsonPath) {
        Number actual = context.getLastResponse().path(jsonPath);
        assertThat("Le champ " + jsonPath + " doit être > 0", actual.intValue(), greaterThan(0));
    }

    @Then("le champ numérique JSON {string} doit valoir {double}")
    public void verifyJsonFieldEqualsNumber(String jsonPath, double expectedValue) {
        Number actual = context.getLastResponse().path(jsonPath);
        assertThat(actual.doubleValue(), closeTo(expectedValue, 0.01));
    }

    @Then("le champ booléen JSON {string} doit valoir true")
    public void verifyJsonFieldIsTrue(String jsonPath) {
        context.getLastResponse()
                .then()
                .body(jsonPath, equalTo(true));
    }

    @Then("le champ JSON {string} ne doit pas être vide")
    public void verifyJsonFieldNotEmpty(String jsonPath) {
        context.getLastResponse()
                .then()
                .body(jsonPath, not(emptyOrNullString()));
    }

    @Then("la liste JSON {string} doit contenir exactement {int} éléments")
    public void verifyJsonListExactSize(String jsonPath, int expectedSize) {
        context.getLastResponse()
                .then()
                .body(jsonPath, hasSize(expectedSize));
    }

    @Then("la liste JSON {string} doit contenir au moins {int} élément\\(s)")
    public void verifyJsonListMinSize(String jsonPath, int minSize) {
        context.getLastResponse()
                .then()
                .body(jsonPath, hasSize(greaterThan(minSize - 1)));
    }

    @Then("la réponse doit respecter le schéma JSON {string}")
    public void verifyJsonSchema(String schemaClasspathLocation) {
        context.getLastResponse()
                .then()
                .body(matchesJsonSchemaInClasspath(schemaClasspathLocation));
    }

    @Then("le temps de réponse doit être inférieur à {long} millisecondes")
    public void verifyResponseTimeUnder(long maxMillis) {
        context.getLastResponse()
                .then()
                .time(lessThan(maxMillis));
    }
}