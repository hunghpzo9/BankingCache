# ── Stage 1: build ───────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

COPY pom.xml .
COPY src src

RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -q -DskipTests package

# Unpack layered jar (dependencies → separate layer → Docker cache hit)
RUN java -Djarmode=layertools -jar target/*.jar extract

# ── Stage 2: runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copy layers từ nhẹ nhất (ít thay đổi) đến nặng nhất (code mình viết)
COPY --from=build /workspace/dependencies/          ./
COPY --from=build /workspace/spring-boot-loader/    ./
COPY --from=build /workspace/snapshot-dependencies/ ./
COPY --from=build /workspace/application/           ./

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseZGC", "-XX:+ZGenerational", \
  "-XX:TieredStopAtLevel=1", \
  "-Xms64m", "-Xmx256m", \
  "-Dspring.jmx.enabled=false", \
  "org.springframework.boot.loader.launch.JarLauncher"]
