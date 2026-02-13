package com.in2it.cats.workstation.elastic.module.Antl4Parser;

import com.in2it.cats.workstation.elastic.module.service.ParserService;
import com.in2it.filterparser.FilterExpressionLexer;
import com.in2it.filterparser.FilterExpressionParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.elasticsearch.index.query.QueryBuilder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ParserServiceImpl implements ParserService {

    @Override
    public  QueryBuilder queryStringParser(String queryInStringFormat) {

        //do not delete sample data for testing

//        String sampleInput1 = "(MONTH MATCHES 'Jun')";
//        String sampleInput2 = "(MONTH MATCHES 'Jun.*' AND HOUR MATCHES '17.*') OR (greedydata2 = 'Built' AND YEAR MATCHES '2025.*')";
//        String sampleInput3 = "MONTH = 'Jun' AND HOUR = '14' AND YEAR = '2025' AND MINUTE = '28' AND SECOND = '43' AND device_id = '41.160.68.245' AND level = '6' AND pri = '190' AND parsed = 'true' AND device_vendor = 'Cisco' AND MONTHDAY = '26'\n";
//        String sampleInput4 = "(firstLayer.greedydata2 CONTAINS 'inside_switch:10.50.55.241/52635' AND firstLayer.greedydata4 CONTAINS 'Liquid_internet:41.160.68.245/52635')\n";
//        String sampleInput5 = "(MONTH = 'Jun' AND (HOUR = '14' OR YEAR = '2025') AND MINUTE = '28') OR (device_id = '41.160.68.245' AND (level = '6' OR pri = '190') AND (parsed = 'true' AND device_vendor = 'Cisco')) AND (firstLayer.greedydata2 CONTAINS 'inside_switch:10.50.55.241/52635' AND firstLayer.greedydata4 CONTAINS 'Liquid_internet:41.160.68.245/52635')\n";
//        String sampleInput6 = "(MONTH = 'Jun' AND HOUR = '14' AND YEAR = '2025') AND (device_vendor = 'Cisco' OR device_vendor = 'Huawei' OR device_vendor = 'Juniper') AND firstLayer.greedydata2 CONTAINS 'inside_switch:10.50.55.241/52635'\n";
        com.in2it.filterparser.FilterExpressionLexer lexer = new com.in2it.filterparser.FilterExpressionLexer(CharStreams.fromString(queryInStringFormat));
        com.in2it.filterparser.FilterExpressionParser parser = new com.in2it.filterparser.FilterExpressionParser(new CommonTokenStream(lexer));

        com.in2it.filterparser.FilterExpressionParser.ExpressionContext tree = parser.expression();

        ExpressionToElasticVisitor visitor = new ExpressionToElasticVisitor();
        QueryBuilder boolQuery = visitor.visit(tree);

        return  boolQuery;
    }
    public boolean evaluateJsonAgainstQuery(String query, Map<String,Object> docMap){
        FilterExpressionLexer lexer = new FilterExpressionLexer(CharStreams.fromString(query));
        FilterExpressionParser parser = new FilterExpressionParser(new CommonTokenStream(lexer));
        ParseTree tree = parser.expression();

        ExpressionJsonEvaluatorVisitor evaluator = new ExpressionJsonEvaluatorVisitor(docMap);

        return evaluator.visit(tree);
    }

}
