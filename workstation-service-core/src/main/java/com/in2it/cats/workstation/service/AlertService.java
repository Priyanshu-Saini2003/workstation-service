package com.in2it.cats.workstation.service;

import com.corundumstudio.socketio.SocketIOClient;
import com.in2it.cats.workstation.model.AddAlertTagDTO;
import com.in2it.cats.workstation.model.AlertCustomViewDTO;
import com.in2it.cats.workstation.model.AlertRequestDTO;
import com.in2it.cats.workstation.model.AlertVolumeGraphReqDTO;
import com.in2it.cats.workstation.model.ResolveCategoryDTO;
import com.in2it.cats.workstation.model.ResponseDTO;
import com.in2it.cats.workstation.model.WorkLogDTO;



import java.util.Map;

public interface AlertService {

    ResponseDTO getAllResolutionCategory();
    ResponseDTO getAlertStatus();
    ResponseDTO updateAlertStatus(String alertId,String status);
    ResponseDTO resolveCategoryStatus(ResolveCategoryDTO resolveCategoryDTO);
    Map<String, Object> getAlertData(String room, AlertRequestDTO alertRequestDTO);
    Map<String, Object> getPaginatedAlert(AlertRequestDTO alertRequestDTO);
    ResponseDTO getAlertDetails(String alertId);
    ResponseDTO createWorkLog(WorkLogDTO ticketLogDTO);
    ResponseDTO getWorkflowLogEntry(String id, String ticketId);
    Map getAlertVolumeGraph(AlertVolumeGraphReqDTO volumeGraphReqDTO);
    ResponseDTO getAlertHeaderWithCount();
    ResponseDTO applyTagsOnAlert(AddAlertTagDTO addAlertTagDTO);
    ResponseDTO getAlertTags();
    ResponseDTO saveAndUpdateAlertView(AlertCustomViewDTO customViewDTO);
    ResponseDTO getViewDropDown();
    ResponseDTO getViewDropDownViewDetails(String id);
    ResponseDTO isUniqueData(String Name);
    ResponseDTO getWidgetData(String moduleName,  String kpiName);
    ResponseDTO getInstanceDetails(String id);
    ResponseDTO getRunbookDetails(int page, int size, String alertId);
    ResponseDTO saveInstanceDetails(Map<String, Object> instance);
    ResponseDTO getAlertWorklogDetails(String ticketId);
//    ResponseDTO getPublicAndPrivateWorklog(String ticketId);
    ResponseDTO getAlertCount();
    ResponseDTO getAlertList();
    ResponseDTO getAlertList(String searchAfterKey);
}
