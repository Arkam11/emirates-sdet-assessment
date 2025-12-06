package com.assessment.loyalty;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;

/**
 * Main Verticle: wires up router, clients, and service.
 * Listens on a port (from env PORT) or 0 for random port.
 * Writes actual port to shared data map "config" -> "http.port"
 */
public class App extends AbstractVerticle {

    @Override
    public void start(Promise<Void> startPromise) {
        String fxHost = System.getenv().getOrDefault("FX_HOST", "localhost");
        int fxPort = Integer.parseInt(System.getenv().getOrDefault("FX_PORT", "8081"));
        String promoHost = System.getenv().getOrDefault("PROMO_HOST", "localhost");
        int promoPort = Integer.parseInt(System.getenv().getOrDefault("PROMO_PORT", "8082"));
        int listenPort = Integer.parseInt(System.getenv().getOrDefault("PORT", "0")); // 0 => random port in tests

        FxClient fxClient = new FxClient(vertx, fxHost, fxPort);
        PromoClient promoClient = new PromoClient(vertx, promoHost, promoPort);
        LoyaltyService service = new LoyaltyService(vertx, fxClient, promoClient);
        LoyaltyController controller = new LoyaltyController(service);

        Router router = Router.router(vertx);
        router.route().handler(BodyHandler.create());
        router.post("/v1/points/quote").handler(controller::handleQuote);

        vertx.createHttpServer()
            .requestHandler(router)
            .listen(listenPort, ar -> {
                if (ar.succeeded()) {
                    int actualPort = ar.result().actualPort();
                    // store port into shared data so tests can read it
                    vertx.sharedData().getLocalMap("config").put("http.port", actualPort);
                    System.out.println("Server started on port " + actualPort);
                    startPromise.complete();
                } else {
                    startPromise.fail(ar.cause());
                }
            });
    }

    public static void main(String[] args) {
        Vertx.vertx().deployVerticle(new App(), res -> {
            if (res.succeeded()) {
                System.out.println("App deployed");
            } else {
                res.cause().printStackTrace();
            }
        });
    }
}
