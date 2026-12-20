# 阶段1：用 JDK17 + Maven 编译打包
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests

# 阶段2：运行环境，只带 JRE17 和打好的 jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/library-system-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
