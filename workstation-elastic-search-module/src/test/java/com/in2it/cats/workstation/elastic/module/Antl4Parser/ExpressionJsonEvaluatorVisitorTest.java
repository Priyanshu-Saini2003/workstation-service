package com.in2it.cats.workstation.elastic.module.Antl4Parser;

import com.in2it.filterparser.FilterExpressionLexer;
import com.in2it.filterparser.FilterExpressionParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class ExpressionJsonEvaluatorVisitorTest {

    private boolean evaluate(String query, Map<String, Object> json) {
        FilterExpressionLexer lexer = new FilterExpressionLexer(CharStreams.fromString(query));
        FilterExpressionParser parser = new FilterExpressionParser(new CommonTokenStream(lexer));
        ParseTree tree = parser.expression();

        ExpressionJsonEvaluatorVisitor visitor = new ExpressionJsonEvaluatorVisitor(json);

        return visitor.visit(tree);
    }

    @Test
    void testEqualsTrue() {
        Map<String, Object> json = Map.of("MONTH", "Jun");
        assertTrue(evaluate("MONTH = 'Jun'", json));
    }

    @Test
    void testEqualsFalse() {
        Map<String, Object> json = Map.of("MONTH", "Jul");
        assertFalse(evaluate("MONTH = 'Jun'", json));
    }

    @Test
    void testNotEquals() {
        Map<String, Object> json = Map.of("YEAR", "2024");
        assertTrue(evaluate("YEAR != '2025'", json));
    }

    @Test
    void testContainsTrue() {
        Map<String, Object> json = Map.of("vendor", "Cisco Router");
        assertTrue(evaluate("vendor CONTAINS 'Cisco'", json));
    }

    @Test
    void testContainsFalse() {
        Map<String, Object> json = Map.of("vendor", "Huawei");
        assertFalse(evaluate("vendor CONTAINS 'Cisco'", json));
    }

    @Test
    void testMatchesRegexTrue() {
        Map<String, Object> json = Map.of("MONTH", "Jun");
        assertTrue(evaluate("MONTH MATCHES 'Ju.*'", json));
    }

    @Test
    void testMatchesRegexFalse() {
        Map<String, Object> json = Map.of("MONTH", "Dec");
        assertFalse(evaluate("MONTH MATCHES 'Ju.*'", json));
    }

    @Test
    void testGreaterThanTrue() {
        Map<String, Object> json = Map.of("count", 15);
        assertTrue(evaluate("count > 10", json));
    }

    @Test
    void testGreaterThanFalse() {
        Map<String, Object> json = Map.of("count", 5);
        assertFalse(evaluate("count > 10", json));
    }

    @Test
    void testLessThanOrEquals() {
        Map<String, Object> json = Map.of("count", 10);
        assertTrue(evaluate("count <= 10", json));
    }

    @Test
    void testCompareNonNumeric() {
        Map<String, Object> json = Map.of("count", "abc");
        assertFalse(evaluate("count > 10", json));
    }

    @Test
    void testInConditionTrue() {
        Map<String, Object> json = Map.of("MONTH", "Jun");
        assertTrue(evaluate("MONTH IN ('Jun','Jul')", json));
    }

    @Test
    void testInConditionFalse() {
        Map<String, Object> json = Map.of("MONTH", "Dec");
        assertFalse(evaluate("MONTH IN ('Jun','Jul')", json));
    }

    @Test
    void testNotInConditionTrue() {
        Map<String, Object> json = Map.of("MONTH", "Dec");
        assertTrue(evaluate("MONTH NOT IN ('Jun','Jul')", json));
    }

    @Test
    void testNotInConditionFalse() {
        Map<String, Object> json = Map.of("MONTH", "Jun");
        assertFalse(evaluate("MONTH NOT IN ('Jun','Jul')", json));
    }

    @Test
    void testIsNullTrue() {
        Map<String, Object> json = new HashMap<>();
        json.put("field", null);
        assertTrue(evaluate("field IS NULL", json));
    }

    @Test
    void testIsNotNullTrue() {
        Map<String, Object> json = Map.of("field", "value");
        assertTrue(evaluate("field IS NOT NULL", json));
    }

   

   

    @Test
    void testNotExistsTrue() {
        Map<String, Object> json = new HashMap<>();
        assertTrue(evaluate("field NOT EXISTS", json));
    }

   

    @Test
    void testAndCondition() {
        Map<String, Object> json = Map.of("A", "1", "B", "2");
        assertTrue(evaluate("A = '1' AND B = '2'", json));
    }

    @Test
    void testOrCondition() {
        Map<String, Object> json = Map.of("A", "1");
        assertTrue(evaluate("A = '1' OR B = '2'", json));
    }

    @Test
    void testNotCondition() {
        Map<String, Object> json = Map.of("A", "1");
        assertTrue(evaluate("NOT A = '2'", json));
    }

    @Test
    void testNestedExpression() {
        Map<String, Object> json = Map.of("A", "1", "B", "2");
        assertTrue(evaluate("(A = '1' AND (B = '2' OR C = '3'))", json));
    }

    @Test
    void testNestedFieldPath() {
        Map<String, Object> nested = new HashMap<>();
        nested.put("count", 5);

        Map<String, Object> json = new HashMap<>();
        json.put("firstLayer", nested);

        assertTrue(evaluate("firstLayer.count = 5", json));
    }

    @Test
    void testNestedFieldPathNotFound() {
        Map<String, Object> json = new HashMap<>();
        assertFalse(evaluate("firstLayer.count = 5", json));
    }
}
