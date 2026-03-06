# Usa build multi-stage para gerar e executar a aplicação Java

# Estágio 1 - Build da Aplicação
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /app

# Copia o pom.xml e faz o download das dependências primero para usar cache do docker
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte
COPY src ./src

# Compila e gera o .jar
RUN mvn clean package -DskipTests

# Estágio 2 - Execução da Aplicação
FROM eclipse-temurin:17-jre-alpine

# Utilizar usuário sem privilégios administrativos para executar o App
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copia o artefacto gerado no estágio anterior
COPY --from=build /app/target/Nutryon-0.0.1-SNAPSHOT.jar app.jar

# Altera a permissão do ficheiro para o usuário não-root
RUN chown -R appuser:appgroup /app

# Define o user
USER appuser

ENV PORT=8080
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
