package com.qa.bdd.steps;

import com.qa.bdd.client.ApiClient;
import com.qa.bdd.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThanOrEqualTo;

/**
 * Step Definitions métier dédiées aux paniers (/carts) et aux calculs financiers associés.
 */
public class CartSteps {

    private final ScenarioContext context;
    private final ApiClient apiClient;

    public CartSteps(ScenarioContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @When("je crée un panier pour l'utilisateur {int} avec les articles suivants :")
    public void createCartWithItems(int userId, DataTable dataTable) {
        var rows = dataTable.asMaps(String.class, String.class);
        List<Object> productsPayload = new ArrayList<>();

        for (var row : rows) {
            productsPayload.add(Map.of(
                    "id", Integer.parseInt(row.get("id")),
                    "quantity", Integer.parseInt(row.get("quantity"))
            ));
        }

        Map<String, Object> body = Map.of(
                "userId", userId,
                "products", productsPayload
        );
        apiClient.post("/carts/add", body);
    }

    @When("je tente de créer un panier vide pour l'utilisateur {int}")
    public void createEmptyCart(int userId) {
        Map<String, Object> body = Map.of(
                "userId", userId,
                "products", List.of()
        );
        apiClient.post("/carts/add", body);
    }

    @Then("les totaux et quantités du panier doivent être mathématiquement cohérents")
    public void verifyCartCalculations() {
        Response response = context.getLastResponse();
        List<?> products = response.path("$.products");

        double expectedCartTotal = 0.0;
        int expectedTotalQuantity = 0;

        for (Object item : products) {
            if (item instanceof Map<?, ?> line) {
                double unitPrice = ((Number) line.get("price")).doubleValue();
                int quantity = ((Number) line.get("quantity")).intValue();
                double lineTotal = ((Number) line.get("total")).doubleValue();

                double expectedLineTotal = unitPrice * quantity;
                assertThat(
                        "Le sous-total d'une ligne doit égaler prix x quantité",
                        lineTotal,
                        closeTo(expectedLineTotal, 0.05)
                );

                expectedCartTotal += lineTotal;
                expectedTotalQuantity += quantity;
            }
        }

        int actualTotalProducts = ((Number) response.path("$.totalProducts")).intValue();
        int actualTotalQuantity = ((Number) response.path("$.totalQuantity")).intValue();
        double actualCartTotal = ((Number) response.path("$.total")).doubleValue();
        double actualDiscountedTotal = ((Number) response.path("$.discountedTotal")).doubleValue();

        assertThat("totalProducts doit correspondre au nombre de lignes", actualTotalProducts, equalTo(products.size()));
        assertThat("totalQuantity doit correspondre à la somme des quantités", actualTotalQuantity, equalTo(expectedTotalQuantity));
        assertThat("total doit correspondre à la somme des sous-totaux", actualCartTotal, closeTo(expectedCartTotal, 0.05));
        assertThat("discountedTotal doit être strictement positif", actualDiscountedTotal, greaterThan(0.0));
        assertThat("discountedTotal ne peut pas dépasser le total brut", actualDiscountedTotal, lessThanOrEqualTo(actualCartTotal));
    }
}