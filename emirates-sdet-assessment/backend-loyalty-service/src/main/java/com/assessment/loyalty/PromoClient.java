package com.assessment.loyalty;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;

/**
 * Simple wrapper to fetch promo by code.
 * GET /promo/{code} -> returns JSON object, e.g. {"bonusPercent":25.0,"expiresAt":"2025-12-31T00:00:00Z"}
 * Returns empty JsonObject on non-2xx.
 */
public class PromoClient {

    private final WebClient client;
    private final String host;
    private final int port;

    public PromoClient(Vertx vertx, String host, int port) {
        this.client = WebClient.create(vertx);
        this.host = host;
        this.port = port;
    }

    public Future<JsonObject> fetchPromo(String promoCode) {
        return client.get(port, host, "/promo/" + promoCode)
            .send()
            .compose(resp -> {
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    return Future.succeededFuture(resp.bodyAsJsonObject());
                } else {
                    return Future.succeededFuture(new JsonObject()); // tolerate missing promo
                }
            });
    }
}
