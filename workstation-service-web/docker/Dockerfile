FROM eclipse-temurin:17-jdk-jammy
RUN mkdir -p  /app/workstation-service
RUN mkdir -p  /source/workstation-service
COPY ./workstation-service-web/target/*.jar /app/workstation-service
COPY ./workstation-service-web/docker/host_entry.sh /app/workstation-service
COPY ./workstation-service-web/docker/start_app.sh /app/workstation-service
COPY ./workstation-service-web/docker/application.properties /app/workstation-service
RUN chmod a+x /app/workstation-service/*
RUN chmod 7777 /app/workstation-service/*
CMD [ "/app/workstation-service/start_app.sh" ]
ENTRYPOINT [ "/bin/sh"]
EXPOSE 9876