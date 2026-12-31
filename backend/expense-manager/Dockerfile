FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY backend/expense-manager/pom.xml .
COPY backend/expense-manager/src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 10000

CMD ["java", "-jar", "app.jar"]
