package com.in2it.cats.workstation.configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.ssl.SSLContexts;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;

@Generated
@Configuration
public class ElasticConfig {

    private static final Logger LOG = LogManager.getLogger(ElasticConfig.class);

    @Value("${spring.elasticsearch.username}")
    private String username;

    @Value("${spring.elasticsearch.password}")
    private String password;

    @Value("${spring.data.elasticsearch.cluster-nodes}")
    private String ipnode;

    @Value("${elasticsearch.auth.enabled}")
    private boolean authEnabled;

    @Bean
    public RestHighLevelClient client() {

        String[] nodeArr = ipnode.split(",");
        List<HttpHost> hosts = new ArrayList<>();
        String scheme = authEnabled ? "https" : "http";
        for (String node : nodeArr) {
            String[] hp = node.trim().split(":");
            hosts.add(new HttpHost(hp[0], Integer.parseInt(hp[1]), scheme));
        }

        RestClientBuilder builder = RestClient.builder(hosts.toArray(new HttpHost[0]));

        if (authEnabled) {

            final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(AuthScope.ANY,
                    new UsernamePasswordCredentials(username, password));

            try {
                SSLContext sslContext = SSLContexts.custom()
                        .loadTrustMaterial(null, (chain, authType) -> true) // dev/test
                        .build();

                builder.setHttpClientConfigCallback(httpClientBuilder ->
                        httpClientBuilder
                                .setDefaultCredentialsProvider(credentialsProvider)
                                .setSSLContext(sslContext)
                                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                );

            } catch (Exception e) {
                throw new RuntimeException("Failed to init SSL context", e);
            }

        }
        else {
            builder.setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder);
        }

        return new RestHighLevelClient(builder);
    }

}
