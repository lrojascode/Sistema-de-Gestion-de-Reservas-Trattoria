# Dockerfile
# Etapa 1: Compilación de la aplicación
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Descargar dependencias en caché
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar código fuente y compilar
COPY src ./src
RUN mvn package -DskipTests -B

# Etapa 2: Imagen de ejecución liviana
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiar el jar compilado desde la etapa anterior
COPY --from=build /app/target/reservas-0.0.1-SNAPSHOT.jar app.jar

# Exponer puerto del backend
EXPOSE 8080

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
