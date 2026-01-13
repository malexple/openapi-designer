# Этап сборки
FROM gradle:8.7-jdk21-alpine AS build
WORKDIR /app
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN gradle build -x test --no-daemon

# Этап запуска
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Создаём пользователя для безопасности
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Копируем jar
COPY --from=build /app/build/libs/*.jar app.jar

# Права
RUN chown -R appuser:appgroup /app
USER appuser

# Порт
EXPOSE 8080

# Healthcheck
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Запуск
ENTRYPOINT ["java", "-jar", "app.jar"]
