package com.in2it.cats.workstation.elastic.module.serviceImpl;

import java.io.IOException;
import java.util.*;

import com.in2it.cats.workstation.elastic.module.model.*;
import com.in2it.cats.workstation.elastic.module.service.ParserService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.lucene.search.TotalHits;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.ShardSearchFailure;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.internal.InternalSearchResponse;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.search.suggest.Suggest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.in2it.cats.workstation.elastic.module.configuration.LocalDateAndTimeUtils;
import com.in2it.cats.workstation.elastic.module.enums.LogicalEnum;
import com.in2it.cats.workstation.elastic.module.service.ElasticSearchService;

@Service
public class ElasticSearchServiceImpl implements ElasticSearchService {

	@Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private ParserService parserService;
	
	private static final Logger LOG = LogManager.getLogger(ElasticSearchServiceImpl.class);
	
	@Override
	public SearchResponse search(ElasticSearchDTO elasticDTO) {
		Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);
        String startTime = "";
        String endTime = "";

        if(elasticDTO.getStartTime() > 0) {
        	startTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getStartTime());
        }
        if(elasticDTO.getEndTime() > 0) {
        	endTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getEndTime());  	
        }
           
        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            int offset = elasticDTO.getPage() * elasticDTO.getSize();
            searchSourceBuilder.from(offset);
            searchSourceBuilder.size(elasticDTO.getSize());
            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
//                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message.keyword", "*" + (elasticDTO.getSearchText()) + "*"));
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message", "*" + (elasticDTO.getSearchText()) + "*"));
                if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//                    boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
                    boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
                }
                if((startTime != null && !startTime.isEmpty()) && (endTime != null && !endTime.isEmpty())) {
                	boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));                	
                }
                searchSourceBuilder.query(boolQuery);
            } else if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
                QueryBuilder queryBuilder = buildQuery(elasticDTO, startTime, endTime);
                searchSourceBuilder.query(queryBuilder);
            } else {
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//                    boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
                    boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
                }
                if((startTime != null && !startTime.isEmpty()) && (endTime != null && !endTime.isEmpty())) {
                	boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime)); 	
                }
                searchSourceBuilder.query(boolQuery);
            }
            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = null;
            LOG.info("Search text : {}", searchRequest.toString());
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (Exception e) {
//                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "validate.inputs");
            	throw new RuntimeException(e);
            }

            return searchResponse;
        }
        return null;   
	}

    @Override
    public SearchResponse searchV2(ElasticSearchV2DTO elasticDTO) {
        Set<String> indexSet = new HashSet<>();
        indexSet.addAll(elasticDTO.getDateLakeIndexNames());
        indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
        String indices = getAllIndexNames(indexSet);
        String startTime = "";
        String endTime = "";

        if(elasticDTO.getStartTime() > 0) {
            startTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getStartTime());
        }
        if(elasticDTO.getEndTime() > 0) {
            endTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getEndTime());
        }

        if (!indices.isEmpty()) {
            SearchRequest searchRequest = new SearchRequest(indices);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            int offset = elasticDTO.getPage() * elasticDTO.getSize();
            searchSourceBuilder.from(offset);
            searchSourceBuilder.size(elasticDTO.getSize());
            searchSourceBuilder.sort("timestamp", SortOrder.DESC);
            if (!elasticDTO.getSearchText().isBlank()) {
//                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message.keyword", "*" + (elasticDTO.getSearchText()) + "*"));
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.wildcardQuery("message", "*" + (elasticDTO.getSearchText()) + "*"));
                if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//                    boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
                    boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
                }
                if((!startTime.isBlank()) && (!endTime.isBlank())) {
                    boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));
                }
                searchSourceBuilder.query(boolQuery);
            } else if (!elasticDTO.getQueryInStringFormat().isBlank()) {
                searchSourceBuilder.query(parserService.queryStringParser(elasticDTO.getQueryInStringFormat()));
            } else {
                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
                    boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
                }
                if((!startTime.isBlank()) && (!endTime.isBlank())) {
                    boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));
                }
                searchSourceBuilder.query(boolQuery);
            }
            searchRequest.source(searchSourceBuilder);
            SearchResponse searchResponse = null;
            LOG.info("Search text : {}", searchRequest.toString());
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (Exception e) {
//                throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "validate.inputs");
                throw new RuntimeException(e);
            }

            return searchResponse;
        }
        return null;
    }

    @Override
    public Boolean compareJsonWithString(Map<String,Object> docMap, String queryInString){
        Boolean flag = parserService.evaluateJsonAgainstQuery(queryInString,docMap);
        return flag;
    }

    private String getAllIndexNames(Set<String> indexList) {
            StringBuffer indices = new StringBuffer();
            for (String index : indexList) {
                indices.append(index.toLowerCase() + ",");
            }
            if (indices.length() > 0) {
                indices.deleteCharAt(indices.length() - 1);
            }
            return indices.toString();
        }
        
        private QueryBuilder buildQuery(ElasticSearchDTO elasticDTO, String startTime, String endTime) {
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//                boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
                boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
            }

            if((startTime != null && !startTime.isEmpty()) && (endTime != null && !endTime.isEmpty())) {
            	boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));
            }

            if (elasticDTO.getFilters() != null) {
                for (ElasticSearchFilterGroupDTO group : elasticDTO.getFilters()) {
                    QueryBuilder groupQuery = buildGroupQuery(group);//call 2 times
                    if(group.getLogical()!=null)
                    applyLogicalOperator(boolQuery, group.getLogical(), groupQuery);
                }
            }
            return boolQuery;
        }
        
        private QueryBuilder buildGroupQuery(ElasticSearchFilterGroupDTO group) {
            BoolQueryBuilder groupQuery = QueryBuilders.boolQuery();

            if (group.getFilters() != null) {//only this will call
                for (ElasticSearchFilterDTO filter : group.getFilters()) {
                    QueryBuilder conditionQuery = buildConditionQuery(filter);
                    if(group.getLogical()!=null)
                    applyLogicalOperator(groupQuery, group.getLogical(), conditionQuery);
                }
            }

            if (group.getGroups() != null) {
                for (ElasticSearchFilterGroupDTO subgroup : group.getGroups()) {
                    QueryBuilder subgroupQuery = buildGroupQuery(subgroup);
                    if(subgroup.getLogical()!=null)
                    applyLogicalOperator(groupQuery, subgroup.getLogical(), subgroupQuery);
                }
            }
            return groupQuery;
        }
        
        private void applyLogicalOperator(BoolQueryBuilder boolQuery, LogicalEnum logical, QueryBuilder query) {
            switch (logical) {
                case AND:
                    boolQuery.must(query);
                    break;
                case OR:
                    boolQuery.should(query);
                    break;
                case NOT:
                    boolQuery.mustNot(query);
                    break;
            }
        }

    private QueryBuilder buildConditionQuery(ElasticSearchFilterDTO filter) {
        String field = filter.getField();
        String value = filter.getValue();

        if (field.startsWith("contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("equals:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_contains:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        } else if (field.startsWith("not_equals:")) {
            return QueryBuilders.termQuery(field.split(":")[1], value);
        } else if (field.startsWith("matches:")) {
            return QueryBuilders.matchQuery(field.split(":")[1], value);
        }else if (field.startsWith("does_not_matches:")) {
            return   QueryBuilders.boolQuery()
                    .mustNot(QueryBuilders.matchQuery(field.split(":")[1], value));
        }else if (field.startsWith("greater_than_or_equals:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .gte(value);
        }else if (field.startsWith("less_than_or_equals:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .lte(value);
        }else if (field.startsWith("greater_than:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .gt(value);
        }else if (field.startsWith("less_than:")) {
            //value should be numeric
            return  QueryBuilders.rangeQuery(field.split(":")[1])
                    .lt(value);
        }else if (field.startsWith("exists:")) {
            return QueryBuilders.existsQuery(field.split(":")[1]);
        } else {
            return QueryBuilders.matchQuery(field, value);
        }
    }
    
    
    @Override
	public AfterKeySearchResponseDTO searchWithSearchAfter(ElasticSearchDTO elasticDTO, String searchAfterKey) {
		Set<String> indexSet = new HashSet<>();
		indexSet.addAll(elasticDTO.getDateLakeIndexNames());
		indexSet.addAll(elasticDTO.getDateWarehouseIndexNames());
		String indices = getAllIndexNames(indexSet);
		String startTime = "";
		String endTime = "";

		if (elasticDTO.getStartTime() > 0) {
			startTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getStartTime());
		}
		if (elasticDTO.getEndTime() > 0) {
			endTime = LocalDateAndTimeUtils.locatDateAndTime_7(elasticDTO.getEndTime());
		}

		if (!indices.isEmpty()) {
			SearchRequest searchRequest = new SearchRequest(indices);
			SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

			int size = (elasticDTO.getSize() > 0) ? elasticDTO.getSize() : 10;
			searchSourceBuilder.size(size);
			searchSourceBuilder.sort("timestamp", SortOrder.DESC);

			boolean useSearchAfter = elasticDTO.getPage() == 0 && elasticDTO.getSize() == 0;

			if (useSearchAfter && searchAfterKey != null && !searchAfterKey.isEmpty()) {
				searchSourceBuilder.searchAfter(new Object[] { searchAfterKey });
			} else if (!useSearchAfter) {
				int offset = elasticDTO.getPage() * elasticDTO.getSize();
				searchSourceBuilder.from(offset);
			}

			if (elasticDTO.getSearchText() != null && !elasticDTO.getSearchText().isEmpty()) {
				BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
//						.must(QueryBuilders.wildcardQuery("message.keyword", "*" + elasticDTO.getSearchText() + "*"));
						.must(QueryBuilders.wildcardQuery("message", "*" + elasticDTO.getSearchText() + "*"));

				if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//					boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
					boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
				}
				if ((startTime != null && !startTime.isEmpty()) && (endTime != null && !endTime.isEmpty())) {
					boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));
				}
				searchSourceBuilder.query(boolQuery);
			} else if (elasticDTO.getFilters() != null && !elasticDTO.getFilters().isEmpty()) {
				QueryBuilder queryBuilder = buildQuery(elasticDTO, startTime, endTime);
				searchSourceBuilder.query(queryBuilder);
			} else {
				BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
				if (elasticDTO.getLogIds() != null && !elasticDTO.getLogIds().isEmpty()) {
//					boolQuery.filter(QueryBuilders.termsQuery("logid.keyword", elasticDTO.getLogIds()));
					boolQuery.filter(QueryBuilders.termsQuery("logid", elasticDTO.getLogIds()));
				}
				if ((startTime != null && !startTime.isEmpty()) && (endTime != null && !endTime.isEmpty())) {
					boolQuery.must(QueryBuilders.rangeQuery("timestamp").from(startTime).to(endTime));
				}
				searchSourceBuilder.query(boolQuery);
			}

			searchRequest.source(searchSourceBuilder);
			SearchResponse searchResponse = null;
			LOG.info("Search text : {}", searchRequest.toString());

			try {
				searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}

			String nextSearchAfterKey = null;
			SearchHit[] hits = searchResponse.getHits().getHits();
			if (hits.length > 0) {
				SearchHit lastHit = hits[hits.length - 1];
				Object[] sortValues = lastHit.getSortValues();
				if (sortValues != null && sortValues.length > 0) {
					nextSearchAfterKey = sortValues[0].toString();
				}
			}

			return new AfterKeySearchResponseDTO(searchResponse, nextSearchAfterKey);
		}
		return null;
	}

	@Override
	public SearchResponse searchAllData(ElasticSearchDTO elasticDTO) {

		List<SearchHit> allHits = new ArrayList<>();

		String searchAfterKey = null;

		while (true) {

			AfterKeySearchResponseDTO responseDTO = searchWithSearchAfter(elasticDTO, searchAfterKey);

			if (responseDTO == null || responseDTO.getSearchResponse() == null
					|| responseDTO.getSearchResponse().getHits().getHits().length == 0) {
				break;
			}

			SearchHit[] hits = responseDTO.getSearchResponse().getHits().getHits();
			allHits.addAll(Arrays.asList(hits));

			searchAfterKey = responseDTO.getSearchAfterKey();

			if (searchAfterKey == null) {
				break;
			}
		}

		SearchHits searchHits = new SearchHits(allHits.toArray(new SearchHit[0]),
				new TotalHits(allHits.size(), TotalHits.Relation.EQUAL_TO), 1.0f);

		Suggest suggest = new Suggest(Collections.emptyList());

		InternalSearchResponse internalSearchResponse = new InternalSearchResponse(searchHits, null, suggest, null,
				false, null, 0);

		SearchResponse searchResponse = new SearchResponse(internalSearchResponse, null, allHits.size(), allHits.size(),
				0, 0, new ShardSearchFailure[0], null);

		return searchResponse;
	}


}
