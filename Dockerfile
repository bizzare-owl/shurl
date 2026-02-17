FROM sapmachine:17-jdk
WORKDIR /app
COPY ./build/libs/shurl-*-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]