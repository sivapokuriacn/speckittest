package com.speckit.hello.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GreetingServiceTest {

    @Test
    @DisplayName("AC-001-1-1 greet returns Hello Speckit")
    void AC_001_1_1_greetReturnsHelloSpeckit() {
        assertEquals("Hello Speckit", new GreetingService().greet().message());
    }
}
