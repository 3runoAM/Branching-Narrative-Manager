package com.brunoam.branching_narrative_manager.shared.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RepositoryUtilsTest {

    private static RepositoryUtils repositoryUtils;

    @BeforeAll
    static void setUp() {
        repositoryUtils = new RepositoryUtils();
    }

    @Test
    void testGetOffset() {
        Integer pagina = 2;
        Integer limite = 10;
        Integer expectedOffset = 10;
        Integer actualOffset = repositoryUtils.getOffset(pagina, limite);
        assertEquals(expectedOffset, actualOffset);
    }

    @Test
    void testFormarLike() {
        String valor = "test";
        String expectedLike = "%test%";
        String actualLike = repositoryUtils.formarLike(valor);
        assertEquals(expectedLike, actualLike);
    }
}
