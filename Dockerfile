# --- Стадія 1: збірка ---
# Використовуємо повний JDK для компіляції
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# Копіюємо Gradle wrapper і конфіги окремо від коду.
# Docker кешує шари — якщо код змінився, але залежності ні,
# ./gradlew dependencies не перевиконується.
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle ./gradle
RUN ./gradlew dependencies --no-daemon -q

# Тепер копіюємо код і збираємо jar
COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# --- Стадія 2: runtime ---
# JRE значно легший за JDK (~200MB vs ~400MB)
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]