package com.devopsmanager.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "app.jwt.secret=VGhpc0lzQVRlc3RTZWNyZXRLZXlGb3JEZXZPcHNNYW5hZ2VyIQ==",
    "app.jwt.expiration-ms=86400000"
})
class DevopsManagerApplicationTests {

    @Test
    void contextLoads() {
    }
}
