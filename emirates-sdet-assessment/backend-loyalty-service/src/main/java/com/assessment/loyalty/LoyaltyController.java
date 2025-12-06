package com.assessment.loyalty;

import com.assessment.loyalty.models.QuoteRequest;
import com.assessment.loyalty.models.QuoteResponse;
import io.vertx.core.json.Json;
import io.vertx.ext.web.RoutingContext;

/**
 * Simple controller: parses JSON body into QuoteRequest and delegates to LoyaltyService.
 * Returns 200 + JSON on success, or 400/500 on error.
 */
public class LoyaltyController {

    private final LoyaltyService service;

    public LoyaltyController(LoyaltyService service) {
        this.service = service;
    }

    public void handleQuote(RoutingContext ctx) {
        try {
            QuoteRequest req = ctx.getBodyAsJson().mapTo(QuoteRequest.class);
            service.calculatePoints(req)
                .onSuccess(resp -> {
                    ctx.response()
                        .putHeader("Content-Type", "application/json")
                        .setStatusCode(200)
                        .end(Json.encodePrettily(resp));
                })
                .onFailure(err -> {
                    String msg = err.getMessage() == null ? "internal error" : err.getMessage();
                    int code = 500;
                    if (err instanceof IllegalArgumentException) code = 400;
                    ctx.response().setStatusCode(code).end(msg);
                });
        } catch (Exception ex) {
            ctx.response().setStatusCode(400).end("bad request");
        }
    }
}
