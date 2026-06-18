FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src
RUN mvn -q package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/uno-cli-1.0.0.jar ./uno-cli.jar

ENTRYPOINT ["java", "-jar", "uno-cli.jar"]
CMD ["--bots", "3", "--games", "1", "--seed", "1"]
