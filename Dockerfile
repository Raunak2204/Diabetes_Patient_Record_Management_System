# Stage 1: Build the WAR with Maven & JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY backend ./backend
COPY frontend ./frontend
RUN mvn clean package -DskipTests

# Stage 2: Run on Apache Tomcat 10.1
FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
# Copies as ROOT.war so the app is served at / instead of /dprms/
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
