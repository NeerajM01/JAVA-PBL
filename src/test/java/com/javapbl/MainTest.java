package com.javapbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    @Test
    void getWelcomeMessageReturnsExpectedMessage() {
        assertEquals("Welcome to JAVA PBL!", Main.getWelcomeMessage());
    }
}
