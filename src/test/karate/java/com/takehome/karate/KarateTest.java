package com.takehome.karate;

import com.intuit.karate.junit5.Karate;
import com.takehome.TakeHomeApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.web.context.WebServerApplicationContext;

class KarateTest {
    private static ConfigurableApplicationContext application;

    @BeforeAll
    static void startTestApplication() {
        application = new SpringApplicationBuilder(TakeHomeApplication.class)
                .web(WebApplicationType.SERVLET)
                .profiles("karate")
                .properties("server.port=0")
                .run();
        int port = ((WebServerApplicationContext) application).getWebServer().getPort();
        System.setProperty("karate.baseUrl", "http://127.0.0.1:" + port);
    }

    @AfterAll
    static void stopTestApplication() {
        if (application != null) {
            application.close();
        }
        System.clearProperty("karate.baseUrl");
    }

    @Karate.Test
    Karate runFeatures() {
        return Karate.run("classpath:features").relativeTo(getClass());
    }
}
