# Imagen del servicio cuentas-crud (API-CRUD).
# Construir (desde API-CRUD/):  docker build -t cuentas-crud .
# Correr:  docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/rodar_cuentas \
#            -e SPRING_DATASOURCE_USERNAME=postgres -e SPRING_DATASOURCE_PASSWORD=<clave> cuentas-crud

# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Primero solo el pom: las dependencias quedan en caché mientras el pom no cambie.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Las pruebas usan Testcontainers (necesitan Docker), por eso no se ejecutan aquí.
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: ejecución ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario sin privilegios.
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/target/*.jar app.jar
USER app

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
