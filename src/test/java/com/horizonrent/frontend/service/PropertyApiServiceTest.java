package com.horizonrent.frontend.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = com.horizon.Application.class)
class PropertyApiServiceTest {

    @Autowired(required = false)
    private PropertyApiService propertyApiService;

    @Test
    void propertyApiService_IsNotNull() {
        assertThat(propertyApiService).isNotNull();
    }
}
