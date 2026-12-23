# Jenkins builds the jar first (mvn clean package), then this image wraps it.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --chown=10001:10001 target/nft-marketplace-*.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
