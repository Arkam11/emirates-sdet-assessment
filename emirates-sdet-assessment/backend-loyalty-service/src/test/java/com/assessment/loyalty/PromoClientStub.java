package com.assessment.loyalty;

import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

/**
 * Helper to configure Promo WireMock stubs.
 */
public final class PromoClientStub {

    private PromoClientStub() {}

    public static void stubPromo(double bonusPercent, Instant expiresAt) {
        TestConfig.promoServer.resetAll();
        String expires = expiresAt == null ? null : expiresAt.toString();
        String body = "{ \"bonusPercent\": " + bonusPercent;
        if (expires != null) {
            body += ", \"expiresAt\": \"" + expires + "\"";
        }
        body += " }";

        TestConfig.promoServer.stubFor(get(urlPathMatching("/promo/.*"))
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(body)));
    }

    public static void stubEmpty() {
        TestConfig.promoServer.resetAll();
        TestConfig.promoServer.stubFor(get(urlPathMatching("/promo/.*"))
            .willReturn(aResponse().withStatus(404)));
    }
}
