# Etapa 1: compila el proyecto con Maven (no necesitas Maven instalado en tu PC)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Etapa 2: imagen liviana solo con Java para ejecutar el .jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# "datos" es la carpeta db del repositorio (additional_contexts en docker-compose.yml)
COPY --from=datos *.csv datos/
COPY --from=datos fotos datos/fotos
ENV DATOS_DIR=/app/datos FOTOS_DIR=/app/fotos
ENTRYPOINT ["java", "-jar", "app.jar"]
