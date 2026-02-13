package com.in2it.cats.workstation.elastic.module.Antl4Parser;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.elasticsearch.index.query.QueryBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.in2it.cats.workstation.elastic.module.service.ParserService;
@ExtendWith(MockitoExtension.class)
class ParserServiceImplTest {
	
	private ParserService service;

	@BeforeEach
	void setup() {
		service = new ParserServiceImpl();
	}

	@Test
	void testQueryStringParser_simpleEquals() {
		String query = "MONTH = 'Jun'";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testQueryStringParser_andCondition() {
		String query = "MONTH = 'Jun' AND YEAR = '2025'";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testQueryStringParser_orCondition() {
		String query = "MONTH = 'Jun' OR YEAR = '2025'";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testQueryStringParser_contains() {
		String query = "device_vendor CONTAINS 'Cisco'";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testQueryStringParser_matches() {
		String query = "MONTH MATCHES 'Jun.*'";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testQueryStringParser_complex() {
		String query = "(MONTH = 'Jun' AND (HOUR = '14' OR YEAR = '2025'))";

		QueryBuilder result = service.queryStringParser(query);

		assertNotNull(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_trueCase() {
		String query = "MONTH = 'Jun' AND YEAR = '2025'";

		Map<String, Object> doc = new HashMap<>();
		doc.put("MONTH", "Jun");
		doc.put("YEAR", "2025");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertTrue(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_falseCase() {
		String query = "MONTH = 'Jun' AND YEAR = '2024'";

		Map<String, Object> doc = new HashMap<>();
		doc.put("MONTH", "Jun");
		doc.put("YEAR", "2025");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertFalse(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_containsTrue() {
		String query = "device_vendor CONTAINS 'Cisco'";

		Map<String, Object> doc = new HashMap<>();
		doc.put("device_vendor", "Cisco Router");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertTrue(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_containsFalse() {
		String query = "device_vendor CONTAINS 'Huawei'";

		Map<String, Object> doc = new HashMap<>();
		doc.put("device_vendor", "Cisco Router");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertFalse(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_nestedCondition() {
		String query = "(MONTH = 'Jun' AND (YEAR = '2025' OR YEAR = '2024'))";

		Map<String, Object> doc = new HashMap<>();
		doc.put("MONTH", "Jun");
		doc.put("YEAR", "2025");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertTrue(result);
	}

	@Test
	void testEvaluateJsonAgainstQuery_complexFalse() {
		String query = "(MONTH = 'Jun' AND YEAR = '2025') AND device_vendor = 'Huawei'";

		Map<String, Object> doc = new HashMap<>();
		doc.put("MONTH", "Jun");
		doc.put("YEAR", "2025");
		doc.put("device_vendor", "Cisco");

		boolean result = service.evaluateJsonAgainstQuery(query, doc);

		assertFalse(result);
	}
}
