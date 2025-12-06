package com.assessment.loyalty;

import com.assessment.loyalty.models.QuoteRequest;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.*;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(VertxExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LoyaltyControllerTest {

    private Vertx vertx;

    @BeforeAll
    public void setup() {
        TestConfig.startWireMocks();
    }

    @AfterAll
    public void teardown() {
        TestConfig.stopWireMocks();
    }

    @BeforeEach
    public void beforeEach() {
        vertx = Vertx.vertx();
    }

    @AfterEach
    public void afterEach() {
        vertx.close();
    }

    @Test
    public void testValidationRejected(VertxTestContext testContext) {
        vertx.deployVerticle(new App(), ar -> {
            if (ar.failed()) {
                testContext.failNow(ar.cause());
                return;
            }
            int port = (int) vertx.sharedData().getLocalMap("config").get("http.port");
            WebClient client = WebClient.create(vertx);
            // fareAmount <= 0
            client.post(port, "localhost", "/v1/points/quote")
                .putHeader("Content-Type", "application/json")
                .sendBuffer(Buffer.buffer("{\"fareAmount\":0,\"currency\":\"USD\",\"cabinClass\":\"ECONOMY\"}"), resp -> {
                    assertThat(resp.succeeded()).isTrue();
                    assertThat(resp.result().statusCode()).isEqualTo(400);
                    testContext.completeNow();
                });
        });
    }

    @Test
    public void testPromoExpiryAndCap(VertxTestContext testContext) {
        // FX returns 3.67
        FxClientStub.stubRateSuccess(3.67);
        // promo: 25% bonus, expires in 24 hours => should produce PROMO_EXPIRES_SOON
        PromoClientStub.stubPromo(25.0, Instant.now().plusSeconds(24 * 3600L));

        vertx.deployVerticle(new App(), ar -> {
            if (ar.failed()) {
                testContext.failNow(ar.cause());
                return;
            }
            int port = (int) vertx.sharedData().getLocalMap("config").get("http.port");
            WebClient client = WebClient.create(vertx);
            QuoteRequest req = new QuoteRequest();
            // Large fare to exceed cap after bonuses
            req.setFareAmount(20000.0);
            req.setCurrency("USD");
            req.setCabinClass("ECONOMY");
            req.setCustomerTier("PLATINUM");
            req.setPromoCode("BIG");

            client.post(port, "localhost", "/v1/points/quote")
                .putHeader("Content-Type", "application/json")
                .sendJson(req, resp -> {
                    assertThat(resp.succeeded()).isTrue();
                    assertThat(resp.result().statusCode()).isEqualTo(200);
                    var json = resp.result().bodyAsJsonObject();
                    assertThat(json.getInteger("totalPoints")).isLessThanOrEqualTo(50000);
                    assertThat(json.getJsonArray("warnings")).isNotNull();
                    assertThat(json.getJsonArray("warnings").contains("PROMO_EXPIRES_SOON")).isTrue();
                    testContext.completeNow();
                });
        });
    }

    @Test
    public void testFxRetry(VertxTestContext testContext) {
        // first FX call fails, second succeeds with rate 1.5
        FxClientStub.stubRateFailOnceThenSuccess(1.5);
        PromoClientStub.stubPromo(0.0, null);

        vertx.deployVerticle(new App(), ar -> {
            if (ar.failed()) {
                testContext.failNow(ar.cause());
                return;
            }
            int port = (int) vertx.sharedData().getLocalMap("config").get("http.port");
            WebClient client = WebClient.create(vertx);
            QuoteRequest req = new QuoteRequest();
            req.setFareAmount(100.0);
            req.setCurrency("USD");
            req.setCabinClass("ECONOMY");

            client.post(port, "localhost", "/v1/points/quote")
                .putHeader("Content-Type", "application/json")
                .sendJson(req, resp -> {
                    assertThat(resp.succeeded()).isTrue();
                    assertThat(resp.result().statusCode()).isEqualTo(200);
                    var json = resp.result().bodyAsJsonObject();
                    assertThat(json.getDouble("effectiveFxRate")).isEqualTo(1.5);
                    testContext.completeNow();
                });
        });
    }
}
