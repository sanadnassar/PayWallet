FROM maven:3.8.4-openjdk-11-slim AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM openjdk:11.0.11-jdk-slim
WORKDIR /app

COPY --from=build /app/target/PayWallet-*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]