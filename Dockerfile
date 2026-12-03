FROM eclipse-temurin:17.0.10_7-jdk-alpine
WORKDIR /app
COPY junit-platform-console-standalone.jar .
COPY sqlite-jdbc.jar .
COPY src/Main.java .
COPY src/data/transcripts.csv data/transcripts.csv
COPY tests/SafetyTest.java .
RUN javac -cp .:junit-platform-console-standalone.jar Main.java SafetyTest.java
CMD ["java", "-cp", ".:sqlite-jdbc.jar", "Main"]