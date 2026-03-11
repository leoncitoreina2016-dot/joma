# Etapa 1: construir el .war (usando Maven)
FROM maven:3.9.4-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: ejecutar en Tomcat
FROM tomcat:10.1-jdk21
WORKDIR /usr/local/tomcat/webapps/

# Copiamos el .war generado (ajusta el nombre según tu pom.xml)
COPY --from=build /app/target/*.war ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
