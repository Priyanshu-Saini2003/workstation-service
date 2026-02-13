package com.in2it.cats.workstation.elastic.module.Antl4Parser;

import com.in2it.filterparser.FilterExpressionBaseVisitor;
import java.util.*;
import java.util.regex.Pattern;

import com.in2it.filterparser.FilterExpressionParser;
import org.antlr.v4.runtime.tree.TerminalNode;

public class ExpressionJsonEvaluatorVisitor extends FilterExpressionBaseVisitor<Boolean> {

    private final Map<String, Object> json;

    public ExpressionJsonEvaluatorVisitor(Map<String, Object> json) {
        this.json = json;
    }

    @Override
    public Boolean visitExpression(FilterExpressionParser.ExpressionContext ctx) {
        return visit(ctx.orExpression());
    }

    @Override
    public Boolean visitOrExpression(FilterExpressionParser.OrExpressionContext ctx) {
        for (var andCtx : ctx.andExpression()) {
            if (visit(andCtx)) return true;
        }
        return false;
    }

    @Override
    public Boolean visitAndExpression(FilterExpressionParser.AndExpressionContext ctx) {
        for (var notCtx : ctx.notExpression()) {
            if (!visit(notCtx)) return false;
        }
        return true;
    }

    @Override
    public Boolean visitNotExpression(FilterExpressionParser.NotExpressionContext ctx) {
        boolean result = visit(ctx.primaryExpression());
        return ctx.NOT() != null ? !result : result;
    }

    @Override
    public Boolean visitPrimaryExpression(FilterExpressionParser.PrimaryExpressionContext ctx) {
        if (ctx.standardCondition() != null) return visit(ctx.standardCondition());
        if (ctx.inCondition() != null) return visit(ctx.inCondition());
        if (ctx.notInCondition() != null) return visit(ctx.notInCondition());
        if (ctx.isNullCondition() != null) return visit(ctx.isNullCondition());
        if (ctx.isNotNullCondition() != null) return visit(ctx.isNotNullCondition());
        if (ctx.existsCondition() != null) return visit(ctx.existsCondition());
        if (ctx.notExistsCondition() != null) return visit(ctx.notExistsCondition());
        return visit(ctx.expression());
    }

    @Override
    public Boolean visitStandardCondition(FilterExpressionParser.StandardConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        Object actual = getValue(json, field);
        String op = ctx.operator().getText();
        String expected = extractValue(ctx.value());

        switch (op) {
            case "=": return Objects.equals(actual != null ? actual.toString() : null, expected);
            case "!=": return !Objects.equals(actual != null ? actual.toString() : null, expected);
            case "CONTAINS": return actual != null && actual.toString().contains(expected);
            case "MATCHES": return actual != null && Pattern.matches(expected, actual.toString());
            case ">":
            case ">=":
            case "<":
            case "<=":
                return compare(actual, expected, op);
            default: throw new IllegalArgumentException("Unknown operator: " + op);
        }
    }

    @Override
    public Boolean visitInCondition(FilterExpressionParser.InConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        Object actual = getValue(json, field);
        if (actual == null) return false;
        for (var val : ctx.valueList().value()) {
            if (Objects.equals(actual.toString(), extractValue(val))) return true;
        }
        return false;
    }

    @Override
    public Boolean visitNotInCondition(FilterExpressionParser.NotInConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        Object actual = getValue(json, field);
        if (actual == null) return true;
        for (var val : ctx.valueList().value()) {
            if (Objects.equals(actual.toString(), extractValue(val))) return false;
        }
        return true;
    }

    @Override
    public Boolean visitIsNullCondition(FilterExpressionParser.IsNullConditionContext ctx) {
        Object actual = getValue(json, extractField(ctx.fieldPath()));
        return actual == null || actual.toString().equalsIgnoreCase("null");
    }

    @Override
    public Boolean visitIsNotNullCondition(FilterExpressionParser.IsNotNullConditionContext ctx) {
        Object actual = getValue(json, extractField(ctx.fieldPath()));
        return actual != null && !actual.toString().equalsIgnoreCase("null");
    }

    @Override
    public Boolean visitExistsCondition(FilterExpressionParser.ExistsConditionContext ctx) {
        return getValue(json, extractField(ctx.fieldPath())) != null;
    }

    @Override
    public Boolean visitNotExistsCondition(FilterExpressionParser.NotExistsConditionContext ctx) {
        return getValue(json, extractField(ctx.fieldPath())) == null;
    }

    // ------------------ Helper Methods --------------------

    private String extractField(FilterExpressionParser.FieldPathContext ctx) {
        StringBuilder sb = new StringBuilder();
        for (TerminalNode id : ctx.IDENTIFIER()) {
            if (sb.length() > 0) sb.append(".");
            sb.append(id.getText());
        }
        return sb.toString();
    }

    private String extractValue(FilterExpressionParser.ValueContext ctx) {
        if (ctx.STRING() != null) return ctx.STRING().getText().replaceAll("^'|'$", "");
        return ctx.getText();
    }

    private Object getValue(Map<String, Object> map, String field) {
        String[] parts = field.split("\\.");
        Object current = map;
        for (String part : parts) {
            if (!(current instanceof Map)) return null;
            current = ((Map<?, ?>) current).get(part);
        }
        return current;
    }

    private boolean compare(Object actual, String expected, String operator) {
        if (actual == null) return false;
        try {
            double a = Double.parseDouble(actual.toString());
            double b = Double.parseDouble(expected);
            return switch (operator) {
                case ">" -> a > b;
                case ">=" -> a >= b;
                case "<" -> a < b;
                case "<=" -> a <= b;
                default -> false;
            };
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
