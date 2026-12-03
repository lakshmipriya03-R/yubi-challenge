FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY src/Main.java .
RUN javac Main.java
CMD ["java", "Main"]