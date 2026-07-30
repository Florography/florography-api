# 자바 설정
FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

# 빌드를 위해 필요한 파일
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# 실행 권한 부여
RUN chmod +x ./gradlew

# 으존성 패키지
RUN ./gradlew dependencies --no-daemon

# 카피
COPY src src

RUN ./gradlew bootJar --no-daemon -x test

# 자바 설정 (From으로 나뉘면 작업 단위가 나뉘게 됨) -> 현재 2번
FROM eclipse-temurin:21-jdk
WORKDIR /app

# Argument 설정
ARG PROFILE=prod

# 빌드를 카피하여 /app.jar로 이동
COPY --from=builder /app/build/libs/*.jar /app.jar

ENTRYPOINT ["java", "-Dspring.profiles.active=${PROFILE}", "-jar", "/app.jar"]