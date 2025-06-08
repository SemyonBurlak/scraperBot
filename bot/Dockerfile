FROM maven:3.9.9-eclipse-temurin-23-alpine AS build
WORKDIR /workspace

COPY . .

RUN mvn clean package -DskipTests -q -pl bot -am

FROM eclipse-temurin:23-jre-alpine AS runtime
WORKDIR /app

COPY --from=build /workspace/bot/target/bot-*.jar bot.jar

EXPOSE 8080
EXPOSE 8081

ENTRYPOINT ["java", "-jar", "bot.jar"]
