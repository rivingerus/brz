# STAGE 1: BUILD
# Enthält Maven und das vollständige Java 21 JDK.
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

# Abhängigkeiten separat herunterladen,
# damit Docker diesen Schritt cachen kann.
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Produktiven Quellcode und Ressourcen kopieren.
COPY src/main ./src/main

# Erstellt das ausführbare Spring-Boot-JAR.
# Tests führen wir separat aus.
RUN mvn -B package -Dmaven.test.skip=true


# STAGE 2: RUNTIME
# Enthält nur die benötigte Java-Laufzeitumgebung.
FROM eclipse-temurin:21-jre

WORKDIR /app

# Übernimmt ausschließlich das erzeugte JAR.
COPY --from=build /build/target/*.jar /app/app.jar

# Die Anwendung läuft nicht als root.
# Numerische Benutzer-ID ohne besondere Privilegien.
USER 10001:10001

# Startet Java direkt als Hauptprozess des Containers.
# Dadurch kann Java Prozesssignale direkt empfangen.
ENTRYPOINT ["java", "-jar", "/app/app.jar"]