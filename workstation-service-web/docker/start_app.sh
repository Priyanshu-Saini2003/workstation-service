#!/bin/sh

# startup.sh - startup script for the server docker image

echo "Starting workstation-service"

/app/workstation-service/host_entry.sh $HOSTS


export config_file=/app/workstation-service/application.properties
#fi
echo "MONGO_DB_NAME: $MONGO_DB_NAME"
echo "MONGO_DB_IP:           $MONGO_DB_IP"
echo "MONGO_DB_USERNAME:           $MONGO_DB_USERNAME"
echo "MONGO_DB_PASSWORD:           $MONGO_DB_PASSWORD"
echo "EUREKA_URL_IP_PORT_INCLUDE_HTTP:           $EUREKA_URL_IP_PORT_INCLUDE_HTTP"
echo "MONGO_DB_NAME: $MONGO_DB_NAME"
echo "MONGO_DB_IP: $MONGO_DB_IP"
echo "MONGO_DB_USERNAME: $MONGO_DB_USERNAME"
echo "MONGO_DB_PASSWORD: $MONGO_DB_PASSWORD"
echo "EUREKA_URL_IP_PORT_INCLUDE_HTTP: $EUREKA_URL_IP_PORT_INCLUDE_HTTP"
echo "ELASTIC_CLUSTER_NAME: $ELASTIC_CLUSTER_NAME"
echo "ELASTIC_NODES: $ELASTIC_NODES"
echo "ELASTIC_USERNAME: $ELASTIC_USERNAME"
echo "ELASTIC_PASSWORD: $ELASTIC_PASSWORD"
echo "API_GATEWAY: $API_GATEWAY"
echo "SOCKET_PORT: $SOCKET_PORT"
echo "SOCKET_HOST: $SOCKET_HOST"
echo "SCHEDULER_MILLIS: $SCHEDULER_MILLIS"
echo "REDIS_SENTINAL_MASTER: $REDIS_SENTINAL_MASTER"
echo "REDIS_SENTINAL_NODES: $REDIS_SENTINAL_NODES"
echo "SENTINEL: $SENTINEL"
echo "ITSM_URL: $ITSM_URL"
echo "ITSM_AUTHORIZATION: $ITSM_AUTHORIZATION"
echo  "AUTH_ENABLED:    $AUTH_ENABLED"
echo  "ENCRYPTION_KEY:    $ENCRYPTION_KEY"

sed -i "s;##MONGO_DB_NAME##;$MONGO_DB_NAME;" $config_file
sed -i "s;##MONGO_DB_IP##;$MONGO_DB_IP;" $config_file
sed -i "s;##MONGO_DB_USERNAME##;$MONGO_DB_USERNAME;" $config_file
sed -i "s;##MONGO_DB_PASSWORD##;$MONGO_DB_PASSWORD;" $config_file
sed -i "s;##EUREKA_URL_IP_PORT_INCLUDE_HTTP##;$EUREKA_URL_IP_PORT_INCLUDE_HTTP;" $config_file
sed -i "s;##ELASTIC_CLUSTER_NAME##;$ELASTIC_CLUSTER_NAME;" $config_file
sed -i "s;##ELASTIC_NODES##;$ELASTIC_NODES;" $config_file
sed -i "s;##ELASTIC_USERNAME##;$ELASTIC_USERNAME;" $config_file
sed -i "s;##ELASTIC_PASSWORD##;$ELASTIC_PASSWORD;" $config_file
sed -i "s;##API_GATEWAY##;$API_GATEWAY;" $config_file
sed -i "s;##SOCKET_PORT##;$SOCKET_PORT;" $config_file
sed -i "s;##SOCKET_HOST##;$SOCKET_HOST;" $config_file
sed -i "s;##SCHEDULER_MILLIS##;$SCHEDULER_MILLIS;" $config_file
sed -i "s;##REDIS_SENTINAL_MASTER##;$REDIS_SENTINAL_MASTER;" $config_file
sed -i "s;##REDIS_SENTINAL_NODES##;$REDIS_SENTINAL_NODES;" $config_file
sed -i "s;##SENTINEL##;$SENTINEL;" $config_file
sed -i "s;##ITSM_URL##;$ITSM_URL;" $config_file
sed -i "s;##ITSM_AUTHORIZATION##;$ITSM_AUTHORIZATION;" $config_file
sed -i "s;##AUTH_ENABLED##;$AUTH_ENABLED;" $config_file
sed -i "s;##ENCRYPTION_KEY##;$ENCRYPTION_KEY;" $config_file

#/app/kafka-New/bin/kafka-server-start.sh /app/kafka-New/config/server.properties

echo "Using java options config: $JAVA_OPTS"

java ${JAVA_OPTS} -jar  -Dspring.config.location=/app/workstation-service/application.properties  /app/workstation-service/workstation-service-web-*-SNAPSHOT.jar 2>&1 | tee -a /app/workstation-service/server.log

