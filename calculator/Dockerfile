
FROM maven:3.9.7-eclipse-temurin-21 AS build
WORKDIR /src
    
COPY pom.xml pom.xml
COPY calculator/pom.xml calculator/pom.xml
COPY rest/pom.xml rest/pom.xml
    

RUN mvn -q -e -DskipTests -f pom.xml -pl calculator -am dependency:go-offline
    

COPY calculator/ calculator/
COPY rest/ rest/
    

RUN mvn -q -e -DskipTests -f pom.xml -pl calculator -am package
    

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/calculator/target/calculator-1.0.jar app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]
    