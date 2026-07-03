FROM gradle:8.14.2-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY src ./src
COPY public ./public
RUN gradle --no-daemon clean bootJar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/agrokg.jar ./agrokg.jar
COPY public ./public
EXPOSE 8090
ENTRYPOINT ["java", "-jar", "/app/agrokg.jar"]
