# syntax=docker/dockerfile:1.7
# Imagem nativa com GraalVM: compila o serviço Spring Boot para um executável Linux
# (sem JVM em runtime) -> sobe em ~0,1 s e ocupa ~1/4 da memória da versão JVM.
#
#   docker build -t orbita-servico .                    # nativo (padrão)
#   docker build --target jvm -t orbita-servico:jvm .   # JVM, build rápido para desenvolvimento
#   docker build --build-arg VERSAO=sha-1a2b3c4 .        # versão exposta no cabeçalho X-Orbita-Versao

ARG GRAALVM_IMAGE=ghcr.io/graalvm/native-image-community:25
ARG MAVEN_IMAGE=maven:3.9-eclipse-temurin-21

FROM ${MAVEN_IMAGE} AS maven

# ---------- build nativo ----------
FROM ${GRAALVM_IMAGE} AS build-nativo
COPY --from=maven /usr/share/maven /usr/share/maven
ENV PATH=/usr/share/maven/bin:$PATH
WORKDIR /app
COPY pom.xml .
COPY domain/pom.xml domain/
COPY spring/pom.xml spring/
COPY domain/src domain/src
COPY spring/src spring/src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -DskipTests install -pl domain -am \
 && mvn -B -DskipTests -Pnative -f spring/pom.xml native:compile \
 && cp spring/target/spring /app/servico

# ---------- build JVM (alternativa) ----------
FROM ${MAVEN_IMAGE} AS build-jvm
WORKDIR /app
COPY pom.xml .
COPY domain/pom.xml domain/
COPY spring/pom.xml spring/
COPY domain/src domain/src
COPY spring/src spring/src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre AS jvm
WORKDIR /app
COPY --from=build-jvm /app/spring/target/*.jar app.jar
ARG VERSAO=local
ENV ORBITA_VERSAO=$VERSAO
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]

# ---------- runtime nativo (padrão) ----------
FROM debian:bookworm-slim AS nativo
RUN useradd --system --uid 10001 orbita
WORKDIR /app
COPY --from=build-nativo --chown=orbita /app/servico /app/servico
USER orbita
ARG VERSAO=local
ENV ORBITA_VERSAO=$VERSAO
ENTRYPOINT ["/app/servico"]
