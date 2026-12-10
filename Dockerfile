# Etapa 1: Compilacion del frontend
FROM node:24-bookworm-slim AS frontend-build

WORKDIR /build/frontend

COPY frontend/package*.json ./

RUN npm ci

COPY frontend/ ./

RUN npm run build

# Etapa 2: Compilacion del backend
FROM maven:3.9-eclipse-temurin-17 AS backend-build

WORKDIR /build/backend

COPY backend/pom.xml ./

COPY backend/src ./src

COPY --from=frontend-build /build/frontend/dist /build/frontend/dist

RUN mvn -B -Pfrontend-bundle -DskipTests clean package

# Etapa 3: Ejecucion
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=backend-build --chmod=0444 \
/build/backend/target/proveedor-1.0.0.war \
/app/morell-corp.war

ENV SPRING_PROFILES_ACTIVE=prod

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/morell-corp.war"]
