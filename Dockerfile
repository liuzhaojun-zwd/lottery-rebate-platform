# ============================================================
# 抽奖返利平台 — Dockerfile
# 基于 Maven 构建 + JRE 运行时，多阶段构建
# ============================================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY lottery-common/pom.xml lottery-common/
COPY lottery-domain/pom.xml lottery-domain/
COPY lottery-infrastructure/pom.xml lottery-infrastructure/
COPY lottery-application/pom.xml lottery-application/
COPY lottery-api/pom.xml lottery-api/
COPY lottery-bootstrap/pom.xml lottery-bootstrap/
RUN mvn dependency:go-offline -B

COPY . .
RUN mvn clean package -DskipTests -B

# ---- 运行时 ----
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /build/lottery-bootstrap/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]