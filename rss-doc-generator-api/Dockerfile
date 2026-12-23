# Estágio 1: Build (Compilação)
FROM eclipse-temurin:26-jdk-alpine AS build
WORKDIR /app

# Copia os arquivos do Maven para aproveitar o cache de camadas
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw dependency:go-offline

# Copia a configuração de qualidade, o código fonte e gera o JAR
COPY config ./config
COPY src ./src
RUN ./mvnw clean package -DskipTests

# Estágio 2: Runtime (Execução)
FROM eclipse-temurin:26-jre-alpine
WORKDIR /app

# Cria um usuário não-root por segurança
RUN addgroup -S rssgroup && adduser -S rssuser -G rssgroup
USER rssuser

# Copia apenas o JAR gerado no estágio anterior
COPY --from=build /app/target/*.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod

# Configurações de JVM para Cloud/Containers
ENTRYPOINT ["java", \
            "-XX:+UseZGC", \
            "-XX:MaxRAMPercentage=75.0", \
            "-jar", "app.jar"]

EXPOSE 8080
