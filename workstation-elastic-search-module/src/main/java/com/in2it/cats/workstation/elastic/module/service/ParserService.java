package com.in2it.cats.workstation.elastic.module.service;

import org.elasticsearch.index.query.QueryBuilder;

import java.io.IOException;
import java.util.Map;

public interface ParserService {

    public QueryBuilder queryStringParser(String queryInStringFormat);
    public boolean evaluateJsonAgainstQuery(String query, Map<String,Object> docMap);
}
