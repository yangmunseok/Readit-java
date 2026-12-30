FROM node:24-slim AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend .
RUN npm run build -- --outDir dist


FROM maven:3.9.15-eclipse-temurin-25 AS build
COPY . .
COPY --from=frontend /frontend/dist src/main/resources/static/app
RUN mvn clean package "-Dmaven.test.skip=true"


FROM eclipse-temurin:25
COPY --from=build /target/demoProject-0.0.1-SNAPSHOT.jar demo.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java","-jar","demo.jar"]