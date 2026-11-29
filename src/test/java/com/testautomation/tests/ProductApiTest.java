package com.testautomation.tests;
// contient les scénarios de test exécutés par JUnit et leurs vérifications.

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.testautomation.config.Config;
import com.testautomation.helpers.TestData;
import com.testautomation.pojos.*;
import com.testautomation.services.CartService;
import com.testautomation.services.ProductService;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import java.lang.reflect.Type;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductApiTest {

    private static ProductService products;
    private static CartService carts;
    private static final Gson GSON = new Gson();

    private static String productId() {
        return System.getProperty("test.productId",
                Config.get("test.productId") != null ? Config.get("test.productId") : "demo");
    }

    private static String productWithAvailableStock(int minimumQuantity) {
        // parcourt les produits et renvoie l’identifiant du premier dont l’inventaire permet d’ajouter deux articles.
        Response response = products.getAllProducts();
        assertThat(response.statusCode()).isEqualTo(200);

        Type productListType = new TypeToken<List<Product>>() {}.getType();
        List<Product> productList = GSON.fromJson(response.asString(), productListType);

        for (Product product : productList) {
            Response inventory = products.getInventory(product.getProductId());

            if (inventory.statusCode() == 200
                    && inventory.jsonPath().getInt("availableQuantity") >= minimumQuantity) {
                return product.getProductId();
            }
        }

        throw new AssertionError(
                "No product has at least " + minimumQuantity + " available items");
    }

    private static Cart cartFrom(Response response) {
        // convertit l’objet data de la réponse du panier en POJO Cart
        assertThat(response.statusCode()).isEqualTo(200);

        JsonObject responseJson = JsonParser.parseString(response.asString())
                .getAsJsonObject();

        return GSON.fromJson(responseJson.getAsJsonObject("data"), Cart.class);
    }

    @BeforeAll
    static void init() {
        products = new ProductService();
        carts = new CartService();
    }

    @Test
    @Order(1)
    void get_all_products_ok() {
        Response res = products.getAllProducts();
        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.contentType()).contains(ContentType.JSON.toString());
        assertThat(res.jsonPath().getList("$")).isNotNull();
    }

    @Test
    @Order(2)
    void get_product_by_id_ok() {
        Response res = products.getProduct(productId());
        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.contentType()).contains(ContentType.JSON.toString());
        assertThat(res.jsonPath().getString("productId")).isNotNull();
    }

    @Test
    @Order(3)
    void get_inventory_for_product_ok() {
        Response res = products.getInventory(productId());
        assertThat(res.statusCode()).isEqualTo(200);
        assertThat(res.contentType()).contains(ContentType.JSON.toString());
        assertThat(res.jsonPath().getMap("$")).isNotNull();
    }

    @Test
    @Order(4)
    @DisplayName("Get product maps to Product POJO and all fields are present")
    void get_product_maps_to_pojo_with_all_fields() {
        Response res = products.getProduct(productId());
        assertThat(res.statusCode()).isEqualTo(200);

        // Map JSON -> Product POJO using Gson
        Product p = new Gson().fromJson(res.asString(), Product.class);

        // Basic presence assertions
        assertThat(p).isNotNull();
        assertThat(p.getProductId()).isNotBlank();
        assertThat(p.getName()).isNotBlank();
        assertThat(p.getCategory()).isNotBlank();

        // Numeric fields should be present (you can tighten to >= 0 if your API guarantees)
        assertThat(p.getPrice()).isNotNull();
        assertThat(p.getStockQuantity()).isNotNull();
        assertThat(p.getReservedQuantity()).isNotNull();
        assertThat(p.getAvailableQuantity()).isNotNull();
    }

    // Part 3.2 API tests: coverage & flows
    // Representing the different API endpoints, the REst Assured consistency
    // Also support the A5 part.
    @Test
    void get_all_products_returns_expected_product() {
        Response response = products.getAllProducts();
        response.then().statusCode(200).contentType(ContentType.JSON);

        List<Product> productList = GSON.fromJson(
                response.asString(),
                new TypeToken<List<Product>>() {}.getType());

        assertThat(productList).isNotEmpty();
        assertThat(productList)
                .extracting(Product::getProductId)
                .contains(productId());
    }

    @Test
    void get_product_by_id_returns_matching_product() {
        Response response = products.getProduct(productId());
        response.then().statusCode(200).contentType(ContentType.JSON);

        Product product = GSON.fromJson(response.asString(), Product.class);

        assertThat(product.getProductId()).isEqualTo(productId());
        assertThat(product.getName()).isNotBlank();
        assertThat(product.getPrice()).isNotNull().isGreaterThanOrEqualTo(0);
    }

    @Test
    void get_inventory_returns_consistent_quantities() {
        Response response = products.getInventory(productId());
        response.then().statusCode(200).contentType(ContentType.JSON);

        int totalStock = response.jsonPath().getInt("totalStock");
        int reserved = response.jsonPath().getInt("reservedQuantity");
        int available = response.jsonPath().getInt("availableQuantity");

        assertThat(totalStock).isGreaterThanOrEqualTo(0);
        assertThat(reserved).isBetween(0, totalStock);
        assertThat(available).isEqualTo(totalStock - reserved);
    }

    @Test
    // CRUD coverage with the Cart model
    void cart_item_can_be_created_read_updated_and_deleted() {
        String userId = TestData.uniqueUserId("api-test");
        String productId = productWithAvailableStock(2);

        Response created = carts.addItem(
                userId, new AddCartItemRequest(productId, 1));
        created.then().statusCode(200).contentType(ContentType.JSON);
        assertThat(created.jsonPath().getBoolean("success")).isTrue();

        String itemId = created.jsonPath().getString("data.itemId");
        assertThat(itemId).isNotBlank();

        Response read = carts.getCart(userId);
        read.then().statusCode(200);
        Cart cartAfterCreate = cartFrom(read);
        assertThat(cartAfterCreate.getItems()).anySatisfy(item -> {
            assertThat(item.getItemId()).isEqualTo(itemId);
            assertThat(item.getQuantity()).isEqualTo(1);
        });

        Response updated = carts.updateItem(
                userId, itemId, new QuantityRequest(2));
        updated.then().statusCode(200);
        assertThat(updated.jsonPath().getInt("data.newQuantity")).isEqualTo(2);

        Cart cartAfterUpdate = cartFrom(carts.getCart(userId));
        assertThat(cartAfterUpdate.getItems()).anySatisfy(item -> {
            assertThat(item.getItemId()).isEqualTo(itemId);
            assertThat(item.getQuantity()).isEqualTo(2);
        });

        Response deleted = carts.removeItem(userId, itemId);
        deleted.then().statusCode(200);

        Cart cartAfterDelete = cartFrom(carts.getCart(userId));
        assertThat(cartAfterDelete.getItems())
                .extracting(CartItem::getItemId)
                .doesNotContain(itemId);
    }

    @Test
    // Here are 3 cases of negative scenarios for the A4 part of the API tests.
    void get_unknown_product_returns_not_found() {
        Response response = products.getProduct("no-such-product");

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.asString()).isBlank();
    }

    @Test
    void adding_item_with_zero_quantity_returns_bad_request() {
        Response response = carts.addItem(
                TestData.uniqueUserId("api-test"),
                new AddCartItemRequest(productId(), 0));
        response.then().statusCode(400);

        assertThat(response.jsonPath().getString("code"))
                .isEqualTo("INVALID_QUANTITY");
    }

    @Test
    void updating_cart_for_unknown_user_returns_not_found() {
        Response response = carts.updateItem(
                TestData.uniqueUserId("unknown-user"),
                "missing-item",
                new QuantityRequest(1));
        response.then().statusCode(404);

        assertThat(response.jsonPath().getString("code"))
                .isEqualTo("USER_NOT_FOUND");
    }
}
