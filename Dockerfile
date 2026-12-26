# ---------- Stage 1: build the app with Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Download dependencies first (cached unless pom.xml changes).
COPY pom.xml .
RUN mvn -B -q dependency:resolve

COPY src ./src
RUN mvn -B -q package -DskipTests \
 && mvn -B -q dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/libs \
 # JavaFX ships empty placeholder jars next to the real platform jars (e.g. javafx-base-21.jar
 # vs javafx-base-21-linux.jar); only the platform ones are needed on the module path.
 && find target/libs -name 'javafx-*' ! -name '*-linux*' -delete \
 && cp target/Student-App-*.jar target/libs/app.jar

# ---------- Stage 2: slim runtime with the native libraries JavaFX needs ----------
FROM eclipse-temurin:21-jre
RUN apt-get update && apt-get install -y --no-install-recommends \
        libgtk-3-0 libgl1 libxtst6 libxxf86vm1 libasound2t64 fonts-dejavu \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/student-app
COPY --from=build /build/target/libs ./libs

# The SQLite database lives in /data; mount a folder there to keep it.
ENV STUDENTAPP_DB=/data/students.db
VOLUME /data

# prism.order=sw: software rendering, so no GPU drivers are needed inside the container.
ENTRYPOINT ["sh", "-c", "exec java -Dprism.order=sw -Dstudentapp.db=\"$STUDENTAPP_DB\" --module-path libs -m org.example.studentapp/org.example.studentapp.HelloApplication"]
