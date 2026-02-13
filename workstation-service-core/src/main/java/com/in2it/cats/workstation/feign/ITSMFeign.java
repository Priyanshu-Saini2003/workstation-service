package com.in2it.cats.workstation.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(value = "iserveClient", url = "${itsm-dev-url-adapter}")
public interface ITSMFeign {
    @PostMapping(value = "/web/webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> createWorkLogEntry(@RequestParam(name = "version") float version, @RequestParam(name = "json_data") String jsonData, @RequestHeader("Authorization") String authorization);

    @PostMapping(value = "/web/webservices/rest.php", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    Map<String,Object> getWorkLogEntry(@RequestParam(name = "version") float version, @RequestParam(name = "json_data") String jsonData, @RequestHeader("Authorization") String authorization);


}
