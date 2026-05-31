FROM openjdk:11.0.11-jdk-slim
ADD target/PayWallet-*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]