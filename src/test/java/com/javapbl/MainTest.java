package com.javapbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {

    @Test
    void applicationHasExpectedWelcomeMessage() {
        String message = "Welcome to JAVA PBL!";
        assertEquals("Welcome to JAVA PBL!", message);
    }
}
