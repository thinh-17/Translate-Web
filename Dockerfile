# Multi-stage Dockerfile is not necessary here since we only need to copy the WAR into Tomcat.
# Default Tomcat image uses Java 17 (matching pom). By default this uses Tomcat 9 to keep compatibility
# with apps compiled against javax.servlet. If you want Tomcat 10, change ARG TOMCAT_IMAGE to tomcat:10-jdk17
ARG TOMCAT_IMAGE=tomcat:9.0-jdk17
FROM ${TOMCAT_IMAGE}

# Copy the WAR produced by Maven into webapps folder. Ensure you have run `mvn clean package` before docker build.
# If you want the app served as the root context, rename the WAR to ROOT.war before building the image.
COPY target/TranslateGG.war /usr/local/tomcat/webapps/TranslateGG.war

# Recommended location inside container for mounting Google service account JSON
ENV GOOGLE_APPLICATION_CREDENTIALS=/secrets/service.json

EXPOSE 8080

# Default command is the Tomcat entrypoint from upstream image
