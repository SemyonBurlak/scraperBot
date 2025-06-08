FROM maven:3.9.9-eclipse-temurin-23-alpine AS build
WORKDIR /workspace

COPY . .

RUN mvn clean package -DskipTests -q -pl scrapper -am

FROM eclipse-temurin:23-jre-alpine AS runtime
WORKDIR /app

COPY --from=build /workspace/scrapper/target/scrapper-*.jar scrapper.jar

EXPOSE 8081
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "scrapper.jar"]
