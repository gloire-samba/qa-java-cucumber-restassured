package com.qa.bdd.client;

import java.util.Map;

import com.qa.bdd.context.ScenarioContext;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Client HTTP centralisé basé sur REST Assured (pattern équivalent au Page Object Model pour les API).
 * Toutes les requêtes passent par cette classe afin d'uniformiser la baseUri, les headers JSON
 * et l'enregistrement systématique de la dernière réponse dans le ScenarioContext.
 */
public class ApiClient {

    private final ScenarioContext context;

    // PicoContainer injecte automatiquement la même instance de ScenarioContext que dans les Steps
    public ApiClient(ScenarioContext context) {
        this.context = context;
    }

    /**
     * Construit la spécification de requête commune (baseUri + Content-Type + Accept).
     */
    private RequestSpecification baseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(context.getBaseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public Response get(String endpoint) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                .when()
                    .get(endpoint);
        context.setLastResponse(response);
        return response;
    }

    public Response getWithQueryParams(String endpoint, Map<String, ?> queryParams) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                    .queryParams(queryParams)
                .when()
                    .get(endpoint);
        context.setLastResponse(response);
        return response;
    }

    /**
     * Envoie une requête GET authentifiée par JWT via l'en-tête standard "Authorization: Bearer <token>".
     */
    public Response getWithBearerToken(String endpoint, String token) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                    .header("Authorization", "Bearer " + token)
                .when()
                    .get(endpoint);
        context.setLastResponse(response);
        return response;
    }

    /**
     * Envoie une requête POST avec un payload sérialisé automatiquement en JSON (via Jackson 3).
     */
    public Response post(String endpoint, Object body) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                    .body(body)
                .when()
                    .post(endpoint);
        context.setLastResponse(response);
        return response;
    }

    public Response put(String endpoint, Object body) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                    .body(body)
                .when()
                    .put(endpoint);
        context.setLastResponse(response);
        return response;
    }

    public Response delete(String endpoint) {
        Response response = RestAssured
                .given()
                    .spec(baseSpec())
                .when()
                    .delete(endpoint);
        context.setLastResponse(response);
        return response;
    }
}