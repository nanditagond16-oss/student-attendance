FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/smart-attendance-register-1.0.0.jar /app/app.jar
ENV PORT=3000
EXPOSE 3000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
