package com.qa.bdd.steps;

import com.qa.bdd.client.ApiClient;
import com.qa.bdd.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

/**
 * Step Definitions métier dédiées au catalogue et au cycle de vie des produits (/products).
 */
public class ProductSteps {

    private final ScenarioContext context;
    private final ApiClient apiClient;

    public ProductSteps(ScenarioContext context, ApiClient apiClient) {
        this.context = context;
        this.apiClient = apiClient;
    }

    @When("je consulte le détail du produit d'identifiant {int}")
    public void getProductById(int productId) {
        apiClient.get("/products/" + productId);
    }

    @When("je récupère le catalogue produits avec les paramètres suivants :")
    public void getProductsWithQueryParams(DataTable dataTable) {
        Map<String, String> queryParams = dataTable.asMap(String.class, String.class);
        apiClient.getWithQueryParams("/products", queryParams);
    }

    @When("je recherche des produits avec le mot-clé {string}")
    public void searchProducts(String keyword) {
        apiClient.getWithQueryParams("/products/search", Map.of("q", keyword));
    }

    @When("je crée un nouveau produit avec les données suivantes :")
    public void createProduct(DataTable dataTable) {
        Map<String, String> raw = dataTable.asMap(String.class, String.class);
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", raw.get("title"));
        payload.put("category", raw.get("category"));
        payload.put("price", Double.parseDouble(raw.get("price")));

        apiClient.post("/products/add", payload);
    }

    @When("je mets à jour le produit d'identifiant {int} avec le titre {string} et le prix {double}")
    public void updateProduct(int productId, String newTitle, double newPrice) {
        Map<String, Object> payload = Map.of(
                "title", newTitle,
                "price", newPrice
        );
        apiClient.put("/products/" + productId, payload);
    }

    @When("je supprime le produit d'identifiant {int}")
    public void deleteProduct(int productId) {
        apiClient.delete("/products/" + productId);
    }

    @Then("les prix des produits retournés doivent être triés par ordre croissant")
    public void verifyPricesSortedAscending() {
        List<Number> prices = context.getLastResponse().path("$.products[*].price");

        assertThat("La liste des prix ne doit pas être vide", prices.size(), greaterThan(1));

        for (int i = 1; i < prices.size(); i++) {
            double previousPrice = prices.get(i - 1).doubleValue();
            double currentPrice = prices.get(i).doubleValue();
            assertThat(
                    "Rupture de tri croissant à l'index " + i + " : " + previousPrice + " > " + currentPrice,
                    currentPrice,
                    greaterThanOrEqualTo(previousPrice)
            );
        }
    }

    @Then("au moins un produit retourné doit correspondre au mot-clé {string}")
    public void verifySearchRelevance(String keyword) {
        String normalizedKeyword = keyword.toLowerCase();
        List<?> products = context.getLastResponse().path("$.products");
        boolean hasMatch = false;

        for (Object item : products) {
            if (item instanceof Map<?, ?> product) {
                String title = Objects.toString(product.get("title"), "").toLowerCase();
                String description = Objects.toString(product.get("description"), "").toLowerCase();
                String category = Objects.toString(product.get("category"), "").toLowerCase();

                if (title.contains(normalizedKeyword)
                        || description.contains(normalizedKeyword)
                        || category.contains(normalizedKeyword)) {
                    hasMatch = true;
                    break;
                }
            }
        }

        assertThat(
                "Aucun produit retourné ne contient le mot-clé '" + keyword + "'",
                hasMatch,
                is(true)
        );
    }
}