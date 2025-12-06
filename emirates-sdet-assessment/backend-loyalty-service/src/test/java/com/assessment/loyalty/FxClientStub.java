package com.assessment.loyalty;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

/**
 * Helper to configure FX WireMock stub behaviours.
 */
public final class FxClientStub {

    private FxClientStub() {}

    public static void stubRateSuccess(double rate) {
        TestConfig.fxServer.resetAll();
        TestConfig.fxServer.stubFor(get(urlPathEqualTo("/fx/rate"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"rate\": " + rate + "}")));
    }

    public static void stubRateFailOnceThenSuccess(double successfulRate) {
        TestConfig.fxServer.resetAll();
        TestConfig.fxServer.stubFor(get(urlPathEqualTo("/fx/rate"))
            .inScenario("retry")
            .whenScenarioStateIs(STARTED)
            .willReturn(aResponse().withStatus(500))
            .willSetStateTo("second"));

        TestConfig.fxServer.stubFor(get(urlPathEqualTo("/fx/rate"))
            .inScenario("retry")
            .whenScenarioStateIs("second")
            .willReturn(aResponse().withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"rate\": " + successfulRate + "}")));
    }
}
