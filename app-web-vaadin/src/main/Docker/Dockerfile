#docker build -f src/main/docker/Dockerfile -t anthonyjoel/app-web-vaadin .
#docker push anthonyjoel/app-web-vaadin

FROM gradle:8.4-jdk21 AS builder
WORKDIR /home/gradle/project

COPY --chown=gradle:gradle . .
RUN chmod +x gradlew || true
RUN ./gradlew clean bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-jammy

RUN addgroup --system app && adduser --system --ingroup app app

WORKDIR /app

COPY --from=builder /home/gradle/project/build/libs/*.jar /app/app.jar

USER app

EXPOSE 8082

ENV JAVA_OPTS="-Xms256m -Xmx512m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]