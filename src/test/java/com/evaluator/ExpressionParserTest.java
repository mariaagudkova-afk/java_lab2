package com.evaluator;

import com.evaluator.exception.ExpressionException;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты для ExpressionParser.
 * Покрывают базовую арифметику, приоритет операций, скобки, функции, переменные и ошибки.
 */
class ExpressionParserTest {

    private final ExpressionParser parser = new ExpressionParser();

    @Test
    void testBasicArithmetic() {
        assertEquals(7.0, parser.evaluate("2 + 5"));
        assertEquals(3.0, parser.evaluate("10 - 7"));
        assertEquals(24.0, parser.evaluate("4 * 6"));
        assertEquals(2.5, parser.evaluate("5 / 2"));
    }

    @Test
    void testPrecedence() {
        assertEquals(14.0, parser.evaluate("2 + 3 * 4"));
        assertEquals(10.0, parser.evaluate("(2 + 3) * 2"));
        assertEquals(8.0, parser.evaluate("2 ^ 3"));
    }

    @Test
    void testParentheses() {
        assertEquals(2.0, parser.evaluate("((3 + 5) / (2 + 2))"));
        assertEquals(-5.0, parser.evaluate("(1 - (2 * 3))"));
    }

    @Test
    void testFunctions() {
        assertEquals(0.0, parser.evaluate("sin(0)"));
        assertEquals(1.0, parser.evaluate("cos(0)"));
        assertEquals(2.0, parser.evaluate("sqrt(4)"));
        assertEquals(3.0, parser.evaluate("abs(-3)"));
    }

    @Test
    void testVariables() {
        parser.setVariable("x", 5.0);
        parser.setVariable("y", 3.0);
        assertEquals(8.0, parser.evaluate("x + y"));
        assertEquals(15.0, parser.evaluate("x * y"));
        assertEquals(0.0, parser.evaluate("sqrt(x + 4) - y"));
    }

    @Test
    void testMissingVariables() {
        Set<String> missing = parser.findMissingVariables("a + b * 2");
        assertTrue(missing.contains("a"));
        assertTrue(missing.contains("b"));
        assertEquals(2, missing.size());
    }

    @Test
    void testSyntaxErrors() {
        assertThrows(ExpressionException.class, () -> parser.evaluate("2 + +"));
        assertThrows(ExpressionException.class, () -> parser.evaluate("2 * (3 + 4"));
        assertThrows(ExpressionException.class, () -> parser.evaluate("abc + 1"));
    }

    @Test
    void testDivisionByZero() {
        assertThrows(ExpressionException.class, () -> parser.evaluate("5 / 0"));
        assertThrows(ExpressionException.class, () -> parser.evaluate("10 / (2 - 2)"));
    }
}