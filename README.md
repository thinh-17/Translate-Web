Run the Translate-Web app with Docker

Prerequisites
- Docker installed on Windows
- Maven (to build the WAR)
- Ensure the Google service account JSON file is available if your app uses the V3 API

Steps
1. Build the WAR
   cd /d D:\CLOUD\Translate-Web
   mvn clean package

2a. (Build image + run) Build the Docker image and run via docker-compose
   docker-compose up --build

2b. (Quick run, mount WAR) Alternatively run the official Tomcat 9 image and mount the WAR directly
   docker run --rm -p 8080:8080 -v "D:\\CLOUD\\Translate-Web\\target\\TranslateGG.war:/usr/local/tomcat/webapps/TranslateGG.war" tomcat:9.0-jdk17

Notes
- The project currently uses the `javax.servlet` imports; Tomcat 9 is compatible with this. If you must run Tomcat 10, migrate imports to `jakarta.servlet` or use a Jakarta transformation tool.
- The Docker compose mounts your service account JSON from `C:\Users\Admin\Downloads\youtube-data-project-475005-f3a499d302a0.json` to `/secrets/service.json` inside the container. Update the path in `docker-compose.yml` if necessary.
- To make the app root context, rename `target/TranslateGG.war` to `ROOT.war` before building or mounting.

Viewing
- Open http://localhost:8080/TranslateGG/ after container starts.

Logs
- docker-compose logs -f
- docker logs -f <container-id>

If you want, I can:
- Modify the Java code to read `GOOGLE_APPLICATION_CREDENTIALS` env var instead of hard-coded path (recommended).
- Migrate code to `jakarta.servlet` to run on Tomcat 10.
