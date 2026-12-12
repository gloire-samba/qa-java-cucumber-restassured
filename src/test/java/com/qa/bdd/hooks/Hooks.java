package com.qa.bdd.hooks;

import com.qa.bdd.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.restassured.response.Response;

import java.nio.charset.StandardCharsets;

/**
 * Hooks exécutés automatiquement autour de chaque scénario Cucumber.
 * En cas d'échec, joint automatiquement le détail de la dernière réponse HTTP
 * dans le rapport HTML Cucumber pour accélérer l'analyse en CI.
 */
public class Hooks {

    private final ScenarioContext context;

    public Hooks(ScenarioContext context) {
        this.context = context;
    }

    @After
    public void attachHttpResponseOnFailure(Scenario scenario) {
        Response lastResponse = context.getLastResponse();

        if (scenario.isFailed() && lastResponse != null) {
            String diagnostic = """
                    Status Code: %d
                    Response Time: %d ms
                    Body:
                    %s
                    """.formatted(
                    lastResponse.getStatusCode(),
                    lastResponse.getTime(),
                    lastResponse.getBody().asPrettyString()
            );

            // Pièce jointe visible directement dans target/cucumber-reports/cucumber.html
            scenario.attach(
                    diagnostic.getBytes(StandardCharsets.UTF_8),
                    "text/plain",
                    "Dernière réponse HTTP (diagnostic d'échec)"
            );
        }
    }
}