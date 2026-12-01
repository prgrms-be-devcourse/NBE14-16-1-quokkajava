# 배포용 이미지 (Railway 등). build.gradle.kts 의 Java 25 툴체인에 맞춰 JDK 25 를 쓴다
# 레일웨이 서비스의 Root Directory 를 back/cafeproject 로 두면 이 파일을 자동으로 찾는다

FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# 의존성 먼저 받아 두면 소스만 바뀔 때 캐시를 다시 쓴다
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon > /dev/null

COPY src src
RUN ./gradlew bootJar --no-daemon -x test

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/build/libs/cafeproject-0.0.1-SNAPSHOT.jar app.jar

ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
