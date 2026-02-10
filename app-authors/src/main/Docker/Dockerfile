FROM docker.io/eclipse-temurin:21-jre-alpine

ENV LANGUAGE='en_US:en'

WORKDIR /app

COPY build/libs/*-all.jar app.jar

EXPOSE 8070

CMD ["java", "-jar", "app.jar"]