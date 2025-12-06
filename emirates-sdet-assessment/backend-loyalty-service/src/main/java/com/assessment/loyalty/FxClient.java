package com.assessment.loyalty;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.client.WebClient;

/**
 * Small wrapper around Vert.x WebClient to fetch FX rates from external FX service.
 * Exposes fetchRate(currency) -> Future<Double>
 */
public class FxClient {

    private final WebClient client;
    private final String host;
    private final int port;

    public FxClient(Vertx vertx, String host, int port) {
        this.client = WebClient.create(vertx);
        this.host = host;
        this.port = port;
    }

    /**
     * Calls GET /fx/rate?currency=XXX and expects JSON {"rate": <double>}
     */
    public Future<Double> fetchRate(String currency) {
        return client.get(port, host, "/fx/rate")
            .addQueryParam("currency", currency)
            .send()
            .compose(resp -> {
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    JsonObject body = resp.bodyAsJsonObject();
                    Double rate = body.getDouble("rate");
                    if (rate == null) return Future.failedFuture("rate missing");
                    return Future.succeededFuture(rate);
                } else {
                    return Future.failedFuture("fx service returned " + resp.statusCode());
                }
            });
    }
}
