FROM node:22-alpine AS web
WORKDIR /app/Frontend
COPY Frontend/package*.json ./
RUN npm ci
COPY Frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS java-build
WORKDIR /app/Backend
COPY Backend/ ./
COPY --from=web /app/Frontend/dist /app/Frontend/dist
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package && mkdir /jars && \
    for service in auth-service event-service organizer-service ticket-service payment-service checkin-service notification-service api-gateway; do \
      cp "$service/target/$service-1.0.0.jar" "/jars/$service.jar" || exit 1; \
    done

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S evently && adduser -S evently -G evently
COPY --from=java-build --chown=evently:evently /jars ./services
COPY --chown=evently:evently --chmod=755 infra/entrypoint.sh ./entrypoint.sh
USER evently
ENV SERVICE_NAME=api-gateway
EXPOSE 4000 4101 4102 4103 4104 4105 4106 4107
ENTRYPOINT ["/app/entrypoint.sh"]
