FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp dependency:go-offline
COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp -Dmaven.test.skip=true package && cp target/*.jar /build/application.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/application.jar /app/application.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/application.jar"]
