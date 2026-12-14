FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY pricing-service/pom.xml pricing-service/pom.xml
COPY book-service/pom.xml book-service/pom.xml
COPY pricing-service/src pricing-service/src
RUN mvn -B -ntp -pl pricing-service -am -DskipTests package

FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=build /workspace/pricing-service/target/pricing-service-1.0.0.jar app.jar
USER 10001
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
