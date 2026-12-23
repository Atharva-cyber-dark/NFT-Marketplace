package com.example.nft;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.example.nft.user.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MarketplaceTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    int port;

    @Autowired
    UserRepository users;

    @Test
    void healthCheckIsUp() throws Exception {
        assertThat(get("/actuator/health", null).statusCode()).isEqualTo(200);
    }

    @Test
    void visitorsCanBrowseButNotSell() throws Exception {
        HttpResponse<String> listing = get("/api/nfts", null);
        assertThat(listing.statusCode()).isEqualTo(200);
        assertThat(listing.body()).contains("First Light");

        assertThat(post("/api/nfts", null, nftJson("Sneaky", "1.00")).statusCode()).isEqualTo(401);
    }

    @Test
    void buyingMovesTheNftAndTheCoins() throws Exception {
        String seller = register("seller1");
        String buyer = register("buyer1");
        int id = createNft(seller, "Blue Door", "30.00");

        HttpResponse<String> bought = post("/api/nfts/" + id + "/buy", buyer, priceJson("30.00"));

        assertThat(bought.statusCode()).isEqualTo(200);
        assertThat(JsonPath.<String>read(bought.body(), "$.owner")).isEqualTo("buyer1");
        assertThat(JsonPath.<Boolean>read(bought.body(), "$.listed")).isFalse();
        assertBalance("seller1", "130.00");
        assertBalance("buyer1", "70.00");
        assertThat(get("/api/sales", null).body()).contains("Blue Door");
        assertThat(get("/api/nfts/mine", buyer).body()).contains("Blue Door");

        // The new owner can put it up for sale again, the old one cannot.
        assertThat(post("/api/nfts/" + id + "/list", seller, priceJson("5.00")).statusCode()).isEqualTo(403);
        assertThat(post("/api/nfts/" + id + "/list", buyer, priceJson("45.00")).statusCode()).isEqualTo(200);
    }

    @Test
    void badPurchasesAreRejectedAndCostNothing() throws Exception {
        String seller = register("seller2");
        String buyer = register("buyer2");
        int tooExpensive = createNft(seller, "Gold Tower", "100.01");
        int normal = createNft(seller, "Red Kite", "10.00");

        assertThat(post("/api/nfts/" + tooExpensive + "/buy", buyer, priceJson("100.01")).body())
                .contains("enough coins");
        assertThat(post("/api/nfts/" + normal + "/buy", buyer, priceJson("9.00")).body())
                .contains("price has changed");
        assertThat(post("/api/nfts/" + normal + "/buy", seller, priceJson("10.00")).statusCode()).isEqualTo(409);
        post("/api/nfts/" + normal + "/unlist", seller, "{}");
        assertThat(post("/api/nfts/" + normal + "/buy", buyer, priceJson("10.00")).statusCode()).isEqualTo(409);

        assertBalance("seller2", "100.00");
        assertBalance("buyer2", "100.00");
    }

    @Test
    void onlyOneOfManySimultaneousBuyersWins() throws Exception {
        String seller = register("seller3");
        int id = createNft(seller, "Last One", "20.00");
        List<Callable<Integer>> purchases = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            String buyer = register("racer" + i);
            purchases.add(() -> post("/api/nfts/" + id + "/buy", buyer, priceJson("20.00")).statusCode());
        }

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(purchases.size())) {
            for (Future<Integer> result : pool.invokeAll(purchases)) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).containsOnly(200, 409);
        assertThat(statuses).containsOnlyOnce(200);
        assertBalance("seller3", "120.00");
    }

    @Test
    void loginAndInputRulesAreEnforced() throws Exception {
        register("carol");

        assertThat(post("/api/auth/register", null, credentials("Carol", "password123")).statusCode()).isEqualTo(409);
        assertThat(post("/api/auth/login", null, credentials("carol", "password123")).statusCode()).isEqualTo(200);
        assertThat(post("/api/auth/login", null, credentials("carol", "wrong-password")).statusCode()).isEqualTo(401);
        assertThat(post("/api/auth/login", null, credentials("gallery", "password123")).statusCode()).isEqualTo(401);

        HttpResponse<String> shortPassword = post("/api/auth/register", null, credentials("dave", "short"));
        assertThat(shortPassword.statusCode()).isEqualTo(400);
        assertThat(shortPassword.body()).contains("Password must be 8 to 72 characters");
    }

    private String register(String username) throws Exception {
        HttpResponse<String> response = post("/api/auth/register", null, credentials(username, "password123"));
        assertThat(response.statusCode()).isEqualTo(201);
        return JsonPath.read(response.body(), "$.token");
    }

    private int createNft(String token, String name, String price) throws Exception {
        HttpResponse<String> response = post("/api/nfts", token, nftJson(name, price));
        assertThat(response.statusCode()).isEqualTo(201);
        return JsonPath.read(response.body(), "$.id");
    }

    private void assertBalance(String username, String expected) {
        assertThat(users.findByUsername(username).orElseThrow().getBalance())
                .isEqualByComparingTo(new BigDecimal(expected));
    }

    private static String credentials(String username, String password) {
        return "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password);
    }

    private static String nftJson(String name, String price) {
        return "{\"name\":\"%s\",\"description\":\"Test\",\"price\":%s}".formatted(name, price);
    }

    private static String priceJson(String price) {
        return "{\"price\":%s}".formatted(price);
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return send(HttpRequest.newBuilder().GET(), path, token);
    }

    private HttpResponse<String> post(String path, String token, String json) throws Exception {
        return send(HttpRequest.newBuilder().POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json"), path, token);
    }

    private HttpResponse<String> send(HttpRequest.Builder request, String path, String token) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.uri(URI.create("http://localhost:" + port + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
