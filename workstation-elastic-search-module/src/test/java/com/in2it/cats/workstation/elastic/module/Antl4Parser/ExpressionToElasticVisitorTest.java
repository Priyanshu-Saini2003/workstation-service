package com.in2it.cats.workstation.elastic.module.Antl4Parser;

import com.in2it.filterparser.FilterExpressionLexer;
import com.in2it.filterparser.FilterExpressionParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.elasticsearch.index.query.QueryBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
@ExtendWith(MockitoExtension.class)
class ExpressionToElasticVisitorTest {

	private QueryBuilder parse(String query) {
		FilterExpressionLexer lexer = new FilterExpressionLexer(CharStreams.fromString(query));
		FilterExpressionParser parser = new FilterExpressionParser(new CommonTokenStream(lexer));
		ParseTree tree = parser.expression();

		ExpressionToElasticVisitor visitor = new ExpressionToElasticVisitor();
		return visitor.visit(tree);
	}

	@Test
	void testEqualsOperator() {
		QueryBuilder qb = parse("MONTH = 'Jun'");
		assertNotNull(qb);
		assertTrue(qb.toString().contains("MONTH"));
	}

	@Test
	void testNotEqualsOperator() {
		QueryBuilder qb = parse("MONTH != 'Jun'");
		assertNotNull(qb);
	}

	@Test
	void testContainsOperator() {
		QueryBuilder qb = parse("vendor CONTAINS 'Cisco'");
		assertNotNull(qb);
	}

	@Test
	void testMatchesOperator() {
		QueryBuilder qb = parse("MONTH MATCHES 'Ju.*'");
		assertNotNull(qb);
	}

	@Test
	void testGreaterThan() {
		QueryBuilder qb = parse("count > 10");
		assertNotNull(qb);
	}

	@Test
	void testLessThan() {
		QueryBuilder qb = parse("count < 5");
		assertNotNull(qb);
	}

	@Test
	void testGreaterThanEquals() {
		QueryBuilder qb = parse("count >= 10");
		assertNotNull(qb);
	}

	@Test
	void testLessThanEquals() {
		QueryBuilder qb = parse("count <= 10");
		assertNotNull(qb);
	}

	@Test
	void testInCondition() {
		QueryBuilder qb = parse("MONTH IN ('Jun','Jul')");
		assertNotNull(qb);
	}

	@Test
	void testNotInCondition() {
		QueryBuilder qb = parse("MONTH NOT IN ('Jun','Jul')");
		assertNotNull(qb);
	}

	@Test
	void testIsNullCondition() {
		QueryBuilder qb = parse("field IS NULL");
		assertNotNull(qb);
	}

	@Test
	void testIsNotNullCondition() {
		QueryBuilder qb = parse("field IS NOT NULL");
		assertNotNull(qb);
	}

	@Test
	void testAndExpression() {
		QueryBuilder qb = parse("A = '1' AND B = '2'");
		assertNotNull(qb);
	}

	@Test
	void testOrExpression() {
		QueryBuilder qb = parse("A = '1' OR B = '2'");
		assertNotNull(qb);
	}

	@Test
	void testNotExpression() {
		QueryBuilder qb = parse("NOT A = '1'");
		assertNotNull(qb);
	}

	@Test
	void testNestedExpression() {
		QueryBuilder qb = parse("(A = '1' AND (B = '2' OR C = '3'))");
		assertNotNull(qb);
	}

	@Test
	void testNestedFieldPath() {
		QueryBuilder qb = parse("firstLayer.secondLayer.count = 10");
		assertNotNull(qb);
		assertTrue(qb.toString().contains("firstLayer.secondLayer.count"));
	}

	@Test
	void testIdentifierValue() {
		QueryBuilder qb = parse("status = ACTIVE");
		assertNotNull(qb);
	}

	@Test
	void testNumericValue() {
		QueryBuilder qb = parse("count = 5");
		assertNotNull(qb);
	}

	@Test
	void testUnsupportedOperatorThrows() {
		Exception ex = assertThrows(Exception.class, () -> parse("count ~~ 10"));
		assertNotNull(ex);
	}

	@Test
	void testInvalidValueThrows() {
		Exception ex = assertThrows(Exception.class, () -> parse("count = "));
		assertNotNull(ex);
	}
}
