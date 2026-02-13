package com.in2it.cats.workstation.service;

import java.util.List;
import java.util.Map;

import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.model.*;

public interface WorkStationService {

    ResponseDTO saveSearchQuery(WorkStationSearchQueryDTO workStationSearchQueryDTO);

    List<GraphDetailsDTO> getDataBySourceIdForGraphicalRepresentation(GraphsSpecificDTO requestData, Integer interval);

    ResponseDTO getDataWarehouseIndex(DataWareHouseDTO dataWareHouseDTO);

    ResponseDTO getDataLakeIndexDropDown(DataLakeDTO dataLakeDTO);

    Map<String, Object> getAllWorkStation(int pageNumber, int pageSize, String name);

    String deleteWorkStation(String queryName);

    Map<String, Object> search(ElasticDTO elasticDTO);

    Map<String, Object> searchV2(ElasticSearchV2DTO elasticDTO);

    ResponseDTO getDataLakeDropdown();

    ResponseDTO getDataWareHouseMasterDropdown();

    ResponseDTO getUniqueName(String uniqueName);

    ResponseDTO getAllLogId(LogIdDropDownDTO logIdDropDownDTO);

    ResponseDTO getLogData(String indexId, String logId);

    ResponseDTO getHeaderSuggestion(HeaderSuggestionDTO searchSuggestionDTO);
    
    ResponseDTO getDataSuggestion(DataSuggetionDTO searchSuggestionDTO);

    ResponseDTO getCountAndVolume(CountAndVolumeDTO countAndVolumeDTO);

    ResponseDTO getAllLogsData(List<String> logs, int pageNumber, int pageSize, String search, String startDate, String endDate);

    HeaderDTO getHeaderByModuleNameAndTableName(String moduleName, String tableName);

    ResponseDTO getLogsDataOfCountAndVolume(Map<String, Object> headerData, List<String> indexIds, int pageNumber, int pageSize, String searchMessage, String startDate, String endDate);
    
    ResponseDTO searchWithSearchAfterKey(ElasticSearchDTO elasticSearchDTO, String afterKey);
    
    ResponseDTO searchAllData(ElasticSearchDTO elasticSearchDTO);

    Boolean compareJsonWithString(Map<String,Object> docMap, String queryInString);

}
