package com.jobintel.fetcher.client;


import org.springframework.test.web.client.MockRestServiceServer;

import java.time.Instant;

public class ArbeitnowClientTest {

    private static final Instant Now = Instant.parse("2026-01-01T00:00:00Z");

    private MockRestServiceServer server;
    private ArbeitnowClient client;

}
