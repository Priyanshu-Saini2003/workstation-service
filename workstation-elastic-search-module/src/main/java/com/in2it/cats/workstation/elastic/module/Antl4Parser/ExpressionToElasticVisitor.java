package com.in2it.cats.workstation.elastic.module.Antl4Parser;

//import com.in2it.filterparser.FilterExpressionParser;
//import org.antlr.v4.runtime.tree.TerminalNode;
//import org.elasticsearch.index.query.BoolQueryBuilder;
//import org.elasticsearch.index.query.QueryBuilder;
//import org.elasticsearch.index.query.QueryBuilders;
//
//public class ExpressionToElasticVisitor extends com.in2it.filterparser.FilterExpressionBaseVisitor<QueryBuilder> {
//
//    @Override
//    public QueryBuilder visitExpression(com.in2it.filterparser.FilterExpressionParser.ExpressionContext ctx) {
//        return visit(ctx.orExpression());
//    }
//
//    @Override
//    public QueryBuilder visitOrExpression(com.in2it.filterparser.FilterExpressionParser.OrExpressionContext ctx) {
//        if (ctx.andExpression().size() == 1) {
//            return visit(ctx.andExpression(0));
//        }
//
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        for (com.in2it.filterparser.FilterExpressionParser.AndExpressionContext andCtx : ctx.andExpression()) {
//            boolQuery.should(visit(andCtx));
//        }
//        return boolQuery;
//    }
//
//    @Override
//    public QueryBuilder visitAndExpression(com.in2it.filterparser.FilterExpressionParser.AndExpressionContext ctx) {
//        if (ctx.notExpression().size() == 1) {
//            return visit(ctx.notExpression(0));
//        }
//
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        for (com.in2it.filterparser.FilterExpressionParser.NotExpressionContext notCtx : ctx.notExpression()) {
//            boolQuery.must(visit(notCtx));
//        }
//        return boolQuery;
//    }
//
//    @Override
//    public QueryBuilder visitNotExpression(com.in2it.filterparser.FilterExpressionParser.NotExpressionContext ctx) {
//        QueryBuilder inner = visit(ctx.primaryExpression());
//        if (ctx.NOT() != null) {
//            return QueryBuilders.boolQuery().mustNot(inner);
//        }
//        return inner;
//    }
//
//    @Override
//    public QueryBuilder visitPrimaryExpression(com.in2it.filterparser.FilterExpressionParser.PrimaryExpressionContext ctx) {
//        if (ctx.condition() != null) {
//            return visit(ctx.condition());
//        }
//        return visit(ctx.expression());
//    }
//
//    @Override
//    public QueryBuilder visitCondition(FilterExpressionParser.ConditionContext ctx) {
//        StringBuilder field = new StringBuilder();
//
//        // Reconstruct full field name, including dots
//        for (TerminalNode id : ctx.fieldPath().IDENTIFIER()) {
//            if (field.length() > 0) {
//                field.append(".");
//            }
//            field.append(id.getText());
//        }
//
//        String operator = ctx.operator().getText();
//        String value = ctx.value().getText().replaceAll("^'|'$", "");
//
//        switch (operator) {
//            case "=":
//                return QueryBuilders.termQuery(field.toString(), value);
//            case "!=":
//                return QueryBuilders.boolQuery().mustNot(QueryBuilders.termQuery(field.toString(), value));
//            case "MATCHES":
//                return QueryBuilders.regexpQuery(field.toString(), value);
//            case "CONTAINS":
//                return QueryBuilders.wildcardQuery(field.toString(), "*" + value + "*");
//            case ">":
//                return QueryBuilders.rangeQuery(field.toString()).gt(value);
//            case "<":
//                return QueryBuilders.rangeQuery(field.toString()).lt(value);
//            case ">=":
//                return QueryBuilders.rangeQuery(field.toString()).gte(value);
//            case "<=":
//                return QueryBuilders.rangeQuery(field.toString()).lte(value);
//            default:
//                throw new IllegalArgumentException("Unsupported operator: " + operator);
//        }
//    }
//
////    @Override
////    public QueryBuilder visitCondition(com.in2it.filterparser.FilterExpressionParser.ConditionContext ctx) {
////        String field = ctx.IDENTIFIER(0).getText();
////        String operator = ctx.operator().getText();
////        String value = ctx.value().getText().replaceAll("^'|'$", "");
////
////        switch (operator) {
////            case "=":
////                return QueryBuilders.termQuery(field, value);
////            case "!=":
////                return QueryBuilders.boolQuery().mustNot(QueryBuilders.termQuery(field, value));
////            case "MATCHES":
////                return QueryBuilders.regexpQuery(field, value);
////            case "CONTAINS":
////                return QueryBuilders.wildcardQuery(field, "*" + value + "*");
////            case ">":
////                return QueryBuilders.rangeQuery(field).gt(value);
////            case "<":
////                return QueryBuilders.rangeQuery(field).lt(value);
////            case ">=":
////                return QueryBuilders.rangeQuery(field).gte(value);
////            case "<=":
////                return QueryBuilders.rangeQuery(field).lte(value);
////            default:
////                throw new IllegalArgumentException("Unsupported operator: " + operator);
////        }
////    }


//import org.elasticsearch.index.query.*;
//import org.antlr.v4.runtime.tree.TerminalNode;
//import com.in2it.filterparser.FilterExpressionBaseVisitor;
//import com.in2it.filterparser.FilterExpressionParser;
//
//public class ExpressionToElasticVisitor extends FilterExpressionBaseVisitor<QueryBuilder> {
//
//    @Override
//    public QueryBuilder visitExpression(FilterExpressionParser.ExpressionContext ctx) {
//        return visit(ctx.orExpression());
//    }
//
//    @Override
//    public QueryBuilder visitOrExpression(FilterExpressionParser.OrExpressionContext ctx) {
//        if (ctx.andExpression().size() == 1) {
//            return visit(ctx.andExpression(0));
//        }
//
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        for (FilterExpressionParser.AndExpressionContext andCtx : ctx.andExpression()) {
//            QueryBuilder inner = visit(andCtx);
//            if (inner != null) {
//                boolQuery.should(inner);
//            }
//        }
//        return boolQuery;
//    }
//
//    @Override
//    public QueryBuilder visitAndExpression(FilterExpressionParser.AndExpressionContext ctx) {
//        if (ctx.notExpression().size() == 1) {
//            return visit(ctx.notExpression(0));
//        }
//
//        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
//        for (FilterExpressionParser.NotExpressionContext notCtx : ctx.notExpression()) {
//            QueryBuilder inner = visit(notCtx);
//            if (inner != null) {
//                boolQuery.must(inner);
//            }
//        }
//        return boolQuery;
//    }
//
//    @Override
//    public QueryBuilder visitNotExpression(FilterExpressionParser.NotExpressionContext ctx) {
//        QueryBuilder inner = visit(ctx.primaryExpression());
//        if (ctx.NOT() != null) {
//            return QueryBuilders.boolQuery().mustNot(inner);
//        }
//        return inner;
//    }
//
//    @Override
//    public QueryBuilder visitPrimaryExpression(FilterExpressionParser.PrimaryExpressionContext ctx) {
//        if (ctx.condition() != null) {
//            return visit(ctx.condition());
//        }
//        return visit(ctx.expression());
//    }
//
//    @Override
//    public QueryBuilder visitCondition(FilterExpressionParser.ConditionContext ctx) {
//        // Reconstruct full field name
//        StringBuilder field = new StringBuilder();
//        for (TerminalNode id : ctx.fieldPath().IDENTIFIER()) {
//            if (field.length() > 0) {
//                field.append(".");
//            }
//            field.append(id.getText());
//        }
//
//        String fieldStr = field.toString();
//
//        if (ctx.operator() != null) {
//            String operator = ctx.operator().getText();
//            String value = extractValue(ctx.value());
//
//            switch (operator) {
//                case "=":
//                    return QueryBuilders.termQuery(fieldStr, value);
//                case "!=":
//                    return QueryBuilders.boolQuery().mustNot(QueryBuilders.termQuery(fieldStr, value));
//                case "MATCHES":
//                    return QueryBuilders.regexpQuery(fieldStr, value);
//                case "CONTAINS":
//                    return QueryBuilders.wildcardQuery(fieldStr, "*" + value + "*");
//                case ">":
//                    return QueryBuilders.rangeQuery(fieldStr).gt(value);
//                case "<":
//                    return QueryBuilders.rangeQuery(fieldStr).lt(value);
//                case ">=":
//                    return QueryBuilders.rangeQuery(fieldStr).gte(value);
//                case "<=":
//                    return QueryBuilders.rangeQuery(fieldStr).lte(value);
//                default:
//                    throw new IllegalArgumentException("Unsupported operator: " + operator);
//            }
//        }
//
//        if (ctx.IN() != null && ctx.valueList() != null) {
//            return QueryBuilders.termsQuery(fieldStr, ctx.valueList().value().stream().map(this::extractValue).toArray(String[]::new));
//        }
//
//        if (ctx.NOT() != null && ctx.IN() != null && ctx.valueList() != null) {
//            return QueryBuilders.boolQuery().mustNot(
//                    QueryBuilders.termsQuery(fieldStr, ctx.valueList().value().stream().map(this::extractValue).toArray(String[]::new))
//            );
//        }
//
//        if (ctx.IS() != null && ctx.NULL() != null && ctx.NOT() == null) {
//            return QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(fieldStr));
//        }
//
//        if (ctx.IS() != null && ctx.NOT() != null && ctx.NULL() != null) {
//            return QueryBuilders.existsQuery(fieldStr);
//        }
//
//        if (ctx.EXISTS() != null && ctx.NOT() == null) {
//            return QueryBuilders.existsQuery(fieldStr);
//        }
//
//        if (ctx.NOT() != null && ctx.EXISTS() != null) {
//            return QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(fieldStr));
//        }
//
//        throw new IllegalArgumentException("Unsupported condition: " + ctx.getText());
//    }
//
//    private String extractValue(FilterExpressionParser.ValueContext ctx) {
//        if (ctx.STRING() != null) {
//            return ctx.STRING().getText().replaceAll("^'|'$", "");
//        } else if (ctx.NUMBER() != null) {
//            return ctx.NUMBER().getText();
//        } else if (ctx.IDENTIFIER() != null) {
//            return ctx.IDENTIFIER().getText();
//        } else {
//            throw new IllegalArgumentException("Invalid value: " + ctx.getText());
//        }
//    }
//}

import org.elasticsearch.index.query.*;
import org.antlr.v4.runtime.tree.TerminalNode;
import com.in2it.filterparser.FilterExpressionBaseVisitor;
import com.in2it.filterparser.FilterExpressionParser;

public class ExpressionToElasticVisitor extends FilterExpressionBaseVisitor<QueryBuilder> {

    @Override
    public QueryBuilder visitExpression(FilterExpressionParser.ExpressionContext ctx) {
        return visit(ctx.orExpression());
    }

    @Override
    public QueryBuilder visitOrExpression(FilterExpressionParser.OrExpressionContext ctx) {
        if (ctx.andExpression().size() == 1) {
            return visit(ctx.andExpression(0));
        }
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        for (FilterExpressionParser.AndExpressionContext andCtx : ctx.andExpression()) {
            QueryBuilder inner = visit(andCtx);
            if (inner != null) {
                boolQuery.should(inner);
            }
        }
        return boolQuery;
    }

    @Override
    public QueryBuilder visitAndExpression(FilterExpressionParser.AndExpressionContext ctx) {
        if (ctx.notExpression().size() == 1) {
            return visit(ctx.notExpression(0));
        }
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        for (FilterExpressionParser.NotExpressionContext notCtx : ctx.notExpression()) {
            QueryBuilder inner = visit(notCtx);
            if (inner != null) {
                boolQuery.must(inner);
            }
        }
        return boolQuery;
    }

    @Override
    public QueryBuilder visitNotExpression(FilterExpressionParser.NotExpressionContext ctx) {
        QueryBuilder inner = visit(ctx.primaryExpression());
        if (ctx.NOT() != null) {
            return QueryBuilders.boolQuery().mustNot(inner);
        }
        return inner;
    }

    @Override
    public QueryBuilder visitPrimaryExpression(FilterExpressionParser.PrimaryExpressionContext ctx) {
        if (ctx.standardCondition() != null) {
            return visit(ctx.standardCondition());
        } else if (ctx.inCondition() != null) {
            return visit(ctx.inCondition());
        } else if (ctx.notInCondition() != null) {
            return visit(ctx.notInCondition());
        } else if (ctx.isNullCondition() != null) {
            return visit(ctx.isNullCondition());
        } else if (ctx.isNotNullCondition() != null) {
            return visit(ctx.isNotNullCondition());
        } else if (ctx.existsCondition() != null) {
            return visit(ctx.existsCondition());
        } else if (ctx.notExistsCondition() != null) {
            return visit(ctx.notExistsCondition());
        } else {
            return visit(ctx.expression());
        }
    }

    @Override
    public QueryBuilder visitStandardCondition(FilterExpressionParser.StandardConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        String operator = ctx.operator().getText();
        String value = extractValue(ctx.value());

        switch (operator) {
            case "=":
                return QueryBuilders.termQuery(field, value);
            case "!=":
                return QueryBuilders.boolQuery().mustNot(QueryBuilders.termQuery(field, value));
            case "MATCHES":
                return QueryBuilders.regexpQuery(field, value);
            case "CONTAINS":
                return QueryBuilders.wildcardQuery(field, "*" + value + "*");
            case ">":
                return QueryBuilders.rangeQuery(field).gt(value);
            case "<":
                return QueryBuilders.rangeQuery(field).lt(value);
            case ">=":
                return QueryBuilders.rangeQuery(field).gte(value);
            case "<=":
                return QueryBuilders.rangeQuery(field).lte(value);
            default:
                throw new IllegalArgumentException("Unsupported operator: " + operator);
        }
    }

    @Override
    public QueryBuilder visitInCondition(FilterExpressionParser.InConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.termsQuery(field, ctx.valueList().value().stream().map(this::extractValue).toArray(String[]::new));
    }

    @Override
    public QueryBuilder visitNotInCondition(FilterExpressionParser.NotInConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.boolQuery().mustNot(
                QueryBuilders.termsQuery(field, ctx.valueList().value().stream().map(this::extractValue).toArray(String[]::new))
        );
    }

    @Override
    public QueryBuilder visitIsNullCondition(FilterExpressionParser.IsNullConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(field));
    }

    @Override
    public QueryBuilder visitIsNotNullCondition(FilterExpressionParser.IsNotNullConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.existsQuery(field);
    }

    @Override
    public QueryBuilder visitExistsCondition(FilterExpressionParser.ExistsConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.existsQuery(field);
    }

    @Override
    public QueryBuilder visitNotExistsCondition(FilterExpressionParser.NotExistsConditionContext ctx) {
        String field = extractField(ctx.fieldPath());
        return QueryBuilders.boolQuery().mustNot(QueryBuilders.existsQuery(field));
    }

    private String extractField(FilterExpressionParser.FieldPathContext ctx) {
        StringBuilder field = new StringBuilder();
        for (TerminalNode id : ctx.IDENTIFIER()) {
            if (field.length() > 0) {
                field.append(".");
            }
            field.append(id.getText());
        }
        return field.toString();
    }

    private String extractValue(FilterExpressionParser.ValueContext ctx) {
        if (ctx.STRING() != null) {
            return ctx.STRING().getText().replaceAll("^'|'$", "");
        } else if (ctx.NUMBER() != null) {
            return ctx.NUMBER().getText();
        } else if (ctx.IDENTIFIER() != null) {
            return ctx.IDENTIFIER().getText();
        } else {
            throw new IllegalArgumentException("Invalid value: " + ctx.getText());
        }
    }
}




