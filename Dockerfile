FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system kotaby
COPY --chown=kotaby data ./data
COPY --from=build /app/target/Kotaby-0.0.1-SNAPSHOT.jar app.jar
USER kotaby
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
