package com.qa.bdd.context;

import io.restassured.response.Response;

/**
 * Contexte partagé entre les différentes classes de Step Definitions pendant UN scénario.
 * Instancié automatiquement par cucumber-picocontainer au début de chaque scénario,
 * garantissant une isolation totale (zéro variable static).
 */
public class ScenarioContext {

    private String baseUri = "https://dummyjson.com";
    private Response lastResponse;
    private String accessToken;

    public String getBaseUri() {
        return baseUri;
    }

    public void setBaseUri(String baseUri) {
        this.baseUri = baseUri;
    }

    public Response getLastResponse() {
        return lastResponse;
    }

    public void setLastResponse(Response lastResponse) {
        this.lastResponse = lastResponse;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}
