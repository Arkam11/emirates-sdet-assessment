package com.assessment.loyalty;

import com.github.tomakehurst.wiremock.WireMockServer;

/**
 * Simple TestConfig: start/stop WireMock servers on well-known ports for FX and Promo.
 * In real CI you'd choose random ports, but for the sake of simplicity and test stability
 * we use fixed ports 8081 and 8082 as described in the README.
 */
public class TestConfig {
    public static WireMockServer fxServer;
    public static WireMockServer promoServer;

    public static void startWireMocks() {
        fxServer = new WireMockServer(8081);
        promoServer = new WireMockServer(8082);
        fxServer.start();
        promoServer.start();
    }

    public static void stopWireMocks() {
        if (fxServer != null && fxServer.isRunning()) fxServer.stop();
        if (promoServer != null && promoServer.isRunning()) promoServer.stop();
    }
}
