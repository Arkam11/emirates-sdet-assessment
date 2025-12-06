package com.assessment.loyalty;

import com.assessment.loyalty.models.QuoteRequest;
import com.assessment.loyalty.models.QuoteResponse;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Core business logic:
 * - validate inputs
 * - fetch FX rate with retry
 * - compute base points, tier bonus, promo bonus (via PromoClient)
 * - cap total to 50,000
 * - include warnings for promo expiry / cap
 */
public class LoyaltyService {

    private final FxClient fxClient;
    private final PromoClient promoClient;
    private final Vertx vertx;
    private static final int CAP = 50_000;

    public LoyaltyService(Vertx vertx, FxClient fxClient, PromoClient promoClient) {
        this.vertx = vertx;
        this.fxClient = fxClient;
        this.promoClient = promoClient;
    }

    public Future<QuoteResponse> calculatePoints(QuoteRequest req) {
        // Validation
        if (req == null) {
            return Future.failedFuture(new IllegalArgumentException("request required"));
        }
        if (req.getFareAmount() <= 0.0) {
            return Future.failedFuture(new IllegalArgumentException("fareAmount must be > 0"));
        }
        if (req.getCurrency() == null || req.getCurrency().isBlank()) {
            return Future.failedFuture(new IllegalArgumentException("invalid currency"));
        }
        if (req.getCabinClass() == null || req.getCabinClass().isBlank()) {
            return Future.failedFuture(new IllegalArgumentException("invalid cabinClass"));
        }

        return fetchFxWithRetry(req.getCurrency(), 3)
            .compose(rate -> {
                double converted = req.getFareAmount() * rate;
                int basePoints = (int) Math.round(converted);
                int tierBonus = (int) Math.round(basePoints * getTierMultiplier(req.getCustomerTier()));
                double effectiveFxRate = rate;

                if (req.getPromoCode() != null && !req.getPromoCode().isBlank()) {
                    // fetch promo and compute promo bonus + warnings
                    return promoClient.fetchPromo(req.getPromoCode()).map(promoJson -> {
                        int promoBonus = 0;
                        List<String> warnings = new ArrayList<>();
                        if (promoJson != null && promoJson.containsKey("bonusPercent")) {
                            double bonusPercent = promoJson.getDouble("bonusPercent", 0.0);
                            promoBonus = (int) Math.round(basePoints * (bonusPercent / 100.0));
                            if (promoJson.containsKey("expiresAt")) {
                                try {
                                    Instant expiry = Instant.parse(promoJson.getString("expiresAt"));
                                    Instant now = Instant.now();
                                    if (expiry.isBefore(now)) {
                                        warnings.add("PROMO_EXPIRED");
                                        promoBonus = 0;
                                    } else if (expiry.minusSeconds(48 * 3600).isBefore(now)) {
                                        warnings.add("PROMO_EXPIRES_SOON");
                                    }
                                } catch (DateTimeParseException ignored) {
                                }
                            }
                        }
                        int total = basePoints + tierBonus + promoBonus;
                        if (total > CAP) {
                            total = CAP;
                            warnings.add("CAP_APPLIED");
                        }
                        return new QuoteResponse(basePoints, tierBonus, promoBonus, total, effectiveFxRate, warnings);
                    });
                } else {
                    List<String> warnings = new ArrayList<>();
                    int total = basePoints + tierBonus;
                    if (total > CAP) {
                        total = CAP;
                        warnings.add("CAP_APPLIED");
                    }
                    return Future.succeededFuture(new QuoteResponse(basePoints, tierBonus, 0, total, effectiveFxRate, warnings));
                }
            });
    }

    private Future<Double> fetchFxWithRetry(String currency, int attemptsLeft) {
        Promise<Double> promise = Promise.promise();
        fxClient.fetchRate(currency)
            .onSuccess(rate -> promise.complete(rate))
            .onFailure(err -> {
                if (attemptsLeft > 1) {
                    // slight delay then retry
                    vertx.setTimer(150L, t -> fetchFxWithRetry(currency, attemptsLeft - 1).onComplete(promise));
                } else {
                    promise.fail(err);
                }
            });
        return promise.future();
    }

    private double getTierMultiplier(String tier) {
        if (tier == null) return 0.0;
        switch (tier.toUpperCase()) {
            case "SILVER":
                return 0.15;
            case "GOLD":
                return 0.30;
            case "PLATINUM":
                return 0.50;
            default:
                return 0.0;
        }
    }
}
