FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE=recruitment-service
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -ntp -pl ${SERVICE} -am -DskipTests package \
    && cp ${SERVICE}/target/${SERVICE}-1.0.0-SNAPSHOT.jar /app.jar

FROM eclipse-temurin:21-jre-alpine AS extract
WORKDIR /layers
COPY --from=build /app.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache \
    && addgroup -S -g 10001 app && adduser -S -u 10001 -G app app \
    && mkdir -p /app/storage/cvs && chown -R app:app /app
WORKDIR /app
COPY --from=extract /layers/extracted/dependencies/ ./
COPY --from=extract /layers/extracted/spring-boot-loader/ ./
COPY --from=extract /layers/extracted/snapshot-dependencies/ ./
COPY --from=extract /layers/extracted/application/ ./
USER 10001
ENV PORT=8083
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE ${PORT}
HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=10 \
    CMD wget -qO- http://127.0.0.1:${PORT}/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]