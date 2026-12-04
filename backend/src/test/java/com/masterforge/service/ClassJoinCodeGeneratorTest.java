package com.masterforge.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClassJoinCodeGeneratorTest {

    private final ClassJoinCodeGenerator generator = new ClassJoinCodeGenerator();

    @Test
    void generatesEightUppercaseCharactersWithoutAmbiguousSymbols() {
        String code = generator.generate();

        assertEquals(8, code.length());
        assertEquals(code.toUpperCase(), code);
        assertFalse(code.matches(".*[OI01].*"));
        assertTrue(code.matches("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{8}"));
    }

    @Test
    void generatesDifferentCodesAcrossCalls() {
        assertNotEquals(generator.generate(), generator.generate());
    }
}
