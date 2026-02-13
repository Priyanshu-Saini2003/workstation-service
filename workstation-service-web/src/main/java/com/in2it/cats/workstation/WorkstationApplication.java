package com.in2it.cats.workstation;

import com.cats.acl.token.client.annotation.EnableCatsACLTokenClient;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@OpenAPIDefinition(servers = {@Server(url = "${cats.apigateway.url}", description = "Default Server URL")}, info = @Info(title = "Cats Workstation-Service", version = "1.0", description = "Cats Workstation-Service Application"))
@PropertySource("${swagger.file.path}")
@SecurityScheme(name = "Cats Workstation-Service", scheme = "Bearer", type = SecuritySchemeType.HTTP, in = SecuritySchemeIn.HEADER)
@EnableCatsACLTokenClient
@EnableFeignClients
public class WorkstationApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkstationApplication.class, args);
    }

}
