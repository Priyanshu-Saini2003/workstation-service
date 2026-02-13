package com.in2it.cats.workstation.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.in2it.cats.workstation.elastic.module.model.ElasticSearchV2DTO;
import com.in2it.cats.workstation.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.in2it.cats.workstation.elastic.module.model.ElasticSearchDTO;
import com.in2it.cats.workstation.service.WorkStationInsightsService;
import com.in2it.cats.workstation.service.WorkStationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RequestMapping("/workstation")
@RestController
@SecurityRequirement(name = "Cats Workstation-Service")
public class WorkStationController {

    @Autowired
    WorkStationService workStationService;
    @Autowired
    WorkStationInsightsService insightsService;

    @Operation(summary = "${search.query}")
    @PostMapping("/save-search-query")
    public ResponseEntity<ResponseDTO> saveSearchQuery(@RequestBody WorkStationSearchQueryDTO workStationSearchQueryDTO) {
        ResponseDTO responseDTO = workStationService.saveSearchQuery(workStationSearchQueryDTO);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @Operation(summary = "${graph.query}")
    @PostMapping("/graph-data")
    public ResponseEntity<ResponseDTO> getDataForGraphRepresentation(@RequestBody GraphsSpecificDTO graphsSpecificDTO, @RequestParam(required = false, defaultValue = "30") Integer interval) throws IOException {
        List<GraphDetailsDTO> response = workStationService.getDataBySourceIdForGraphicalRepresentation(graphsSpecificDTO, interval);
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, response, null));
    }


    @Operation(summary = "${dropdown.query}")
    @PostMapping("/date-warehouse-index-name-dropdown")
    public ResponseEntity<ResponseDTO> getIndexNameDeopDownOfDataWarehouse(@RequestBody DataWareHouseDTO dataWareHouseDTO) {
        ResponseDTO responseDTO = workStationService.getDataWarehouseIndex(dataWareHouseDTO);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

    }

    @Operation(summary = "${dropdown.dataIndexName}")
    @PostMapping("/date-lake-index-name-dropdown")
    public ResponseEntity<?> getDataLakeIndexDropDown(@RequestBody DataLakeDTO dataLakeDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getDataLakeIndexDropDown(dataLakeDTO));

    }

    @Operation(summary = "${get.all.work.station}")
    @GetMapping("workstation-data")
    public ResponseEntity<ResponseDTO> getAllWorkStation(@RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "5") int pageSize, @RequestParam(required = false) String name) {
        Map<String, Object> response = workStationService.getAllWorkStation(pageNumber, pageSize, name);
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, response, null));
    }


    @Operation(summary = "${delete.work.station}")
    @DeleteMapping("delete")
    public ResponseEntity<ResponseDTO> deleteWorkStation(@RequestParam String queryName) {
        String response = workStationService.deleteWorkStation(queryName);
        return ResponseEntity.status(HttpStatus.OK).body(new ResponseDTO(true, response, null));
    }

    @Operation(summary = "${elastic.search}")
    @PostMapping("/search/index-log")
    public ResponseEntity<ResponseDTO> search(@RequestBody ElasticDTO elasticDTO) {
        // added sample json for future reference

     /*   {
            "filters": [
            {
                "logical": "AND",
                    "groups": [
                {
                    "logical": "AND",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                },
                {
                    "logical": "OR",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                }
            ]
            },
            {
                "logical": "AND",
                    "groups": [
                {
                    "logical": "AND",
                        "filters": [
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    },
                    {
                        "field": "equals:source",
                            "value": "SA-KUB-WOR-F-TES-02"
                    }
                    ]
                }
            ]
            }
    ],
            "page": 0,
                "size": 10,
                "startTime": "2023-08-23 17:34:14.491",
                "endTime": "2027-08-23 17:34:14.491"
        }*/
        Map<String, Object> response = workStationService.search(elasticDTO);
        return new ResponseEntity<>(new ResponseDTO(true, response, null), HttpStatus.OK);

    }

    @Operation(summary = "${elastic.search}")
    @PostMapping("/searchV2/index-log")
    public ResponseEntity<ResponseDTO> searchV2(@RequestBody ElasticSearchV2DTO elasticDTO) {
        Map<String, Object> response = workStationService.searchV2(elasticDTO);
        return new ResponseEntity<>(new ResponseDTO(true, response, null), HttpStatus.OK);

    }

    @Operation(summary = "${elastic.search}")
    @GetMapping("/compare-json-with-string")
    public ResponseEntity<ResponseDTO> compareJsonWithString(@RequestParam Map<String,Object> docMap,@RequestParam String queryInString) {

        Boolean flag = workStationService.compareJsonWithString(docMap,queryInString);
        return new ResponseEntity<>(new ResponseDTO(true, flag, null), HttpStatus.OK);

    }

    @Operation(summary = "${data.lake.master}")
    @GetMapping("/data-lake-dropdown")
    public ResponseEntity<ResponseDTO> getDataLakeDropdown() {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getDataLakeDropdown());

    }


    @Operation(summary = "${data.warehouse.master}")
    @GetMapping("data-warehouse-dropdown")
    public ResponseEntity<ResponseDTO> getDatawarehouseDropdown() {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getDataWareHouseMasterDropdown());

    }

    @Operation(summary = "${unique.name}")
    @GetMapping("unique-name")
    public ResponseEntity<ResponseDTO> checkUniqueName(@RequestParam String uniqueName) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getUniqueName(uniqueName));

    }


    @Operation(summary = "${logid.name}")
    @PostMapping("logid-dropdown")
    public ResponseEntity<ResponseDTO> getLogId(@RequestBody LogIdDropDownDTO logIdDropDownDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getAllLogId(logIdDropDownDTO));

    }

    @Operation(summary = "${log.view}")
    @GetMapping("view-log-details")
    public ResponseEntity<ResponseDTO> viewLogDetail(@RequestParam String indexId, @RequestParam String logId) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getLogData(indexId, logId));

    }

    @Operation(summary = "${header.search.suggestion}")
    @PostMapping("search-header-suggestion")
    public ResponseEntity<ResponseDTO> getHeaderSuggestion(@RequestBody HeaderSuggestionDTO searchSuggestionDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getHeaderSuggestion(searchSuggestionDTO));

    }

    /**
     * This API take list of index name, header name, and search keyword and return data present in header.
     *
     * @param searchSuggestionDTO
     * @return suggestion data
     */
    @Operation(summary = "${value.search.suggestion}")
    @PostMapping("search-data-suggestion")
    public ResponseEntity<ResponseDTO> getDataSuggestion(@RequestBody DataSuggetionDTO searchSuggestionDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getDataSuggestion(searchSuggestionDTO));

    }

    @Operation(summary = "${count.volume}")
    @PostMapping("count-volume")
    public ResponseEntity<ResponseDTO> getcountAndVolume(@RequestBody CountAndVolumeDTO countAndVolumeDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getCountAndVolume(countAndVolumeDTO));

    }

    @Operation(summary = "${log.id.data}")
    @PostMapping("get-logs-data")
    public ResponseEntity<ResponseDTO> getAllLogsData(@RequestBody LogIdInfoDTO logIdInfoDTO, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getAllLogsData(logIdInfoDTO.getLogIds(), pageNumber, pageSize, logIdInfoDTO.getSearch(), logIdInfoDTO.getStartDate(), logIdInfoDTO.getEndDate()));
    }
    
    @Operation(summary = "${data.present.on.connections}")
    @PostMapping("/data-on-connection")
    public ResponseEntity<ResponseDTO> getDataOnConnection(@RequestBody DocCountOnConnectionDTO indicesDTO) throws IOException
    {
    	return ResponseEntity.status(HttpStatus.OK).body(insightsService.getDataOnConnection(indicesDTO));
    }
    @Operation(summary = "${log.graph}")
    @PostMapping("/log-graphs")
    public ResponseEntity<ResponseDTO> getCurrentAndHistoricalLogs(@RequestBody LogsGraphRequestDTO request)
    {
    	return ResponseEntity.status(HttpStatus.OK).body(insightsService.getCurrentAndHistoricalLogs(request));
    }
    

    @Operation(summary = "${get.headers.by.module.and.table.name}")
    @GetMapping("/headers")
    public ResponseEntity<ResponseDTO> getHeaderByModuleNameAndTableName(@RequestParam(required = true) String moduleName, @RequestParam(required = true) String tableName) {
        HeaderDTO header = workStationService.getHeaderByModuleNameAndTableName(moduleName, tableName);
        return ResponseEntity.ok(new ResponseDTO(true, header, null));
    }

    @Operation(summary = "${log.id.data}")
    @PostMapping("get-logs-data-count-and-volume")
    public ResponseEntity<ResponseDTO> getLogsDataCountAndVolume(@RequestBody LogIdInfoDTO logIdInfoDTO, @RequestParam(defaultValue = "0") int pageNumber, @RequestParam(defaultValue = "10") int pageSize) {
        return ResponseEntity.status(HttpStatus.OK).body(workStationService.getLogsDataOfCountAndVolume(logIdInfoDTO.getHeaderData(),logIdInfoDTO.getIndexName(), pageNumber, pageSize, logIdInfoDTO.getSearch(), logIdInfoDTO.getStartDate(), logIdInfoDTO.getEndDate()));
    }
    
    @Operation(summary = "${search.after.key}")
    @PostMapping("/search-with-afterkey")
    public ResponseDTO searchWithSearchAfterKey(@RequestBody ElasticSearchDTO workStationSearchQueryDTO,@RequestParam(required = false) String afterKey) {
    	return workStationService.searchWithSearchAfterKey(workStationSearchQueryDTO, afterKey);
    }
    
    @Operation(summary = "${all.data.search}")
    @PostMapping("/search-all-data")
    public ResponseDTO searchAllData(@RequestBody ElasticSearchDTO elasticSearchDTO) {
    	return workStationService.searchAllData(elasticSearchDTO);
    }
    
    @GetMapping("/for-testing")
    public String issueTesting() {
    	return "System is up";
    }


}
