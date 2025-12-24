FROM tomcat:11.0.15-jdk25

ENV OXALIS_HOME=/opt/oxalis

RUN rm -rf /usr/local/tomcat/webapps/*

COPY oxalis-ng.war /usr/local/tomcat/webapps/oxalis-ng.war
COPY src/main/resources/oxalis/config ${OXALIS_HOME}

RUN chmod -R 600 ${OXALIS_HOME} \
 && chown -R tomcat:tomcat ${OXALIS_HOME}

EXPOSE 8080

CMD ["catalina.sh", "run"]
