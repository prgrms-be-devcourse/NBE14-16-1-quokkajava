# 백엔드(Spring Boot) 배포 이미지. 사용법은 deploy/README.md.
# 빌드: Gradle로 bootJar 하나를 만든다(테스트는 CI·로컬에서 돌리므로 여기서는 건너뛴다).
FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
# 의존성을 먼저 받아 두면 소스만 바뀔 때 이 층을 다시 쓴다.
RUN ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar -x test

# 실행: JRE만 두고, root가 아닌 사용자로 실행한다.
FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 app \
 && mkdir -p /app/uploads/products \
 && chown -R app /app
WORKDIR /app
COPY --from=build /src/build/libs/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
