# ============================================
# 多阶段构建：Maven 编译 + JRE 运行
# ============================================

# ---- 阶段一：编译 ----
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 先复制 pom.xml 和 checkstyle 配置，利用 Docker 层缓存
COPY pom.xml checkstyle.xml ./
RUN mvn dependency:go-offline -B || true

# 复制源码并编译
COPY src ./src
RUN mvn clean package -DskipTests -B -Pprod

# ---- 阶段二：运行 ----
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 时区
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone

# 非 root 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /build/target/*.jar app.jar

RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "/app/app.jar"]
