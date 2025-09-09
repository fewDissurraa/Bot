FROM gradle:8.10.2-jdk21 AS builder
WORKDIR /source
COPY . .
RUN gradle clean build -x test
RUN java -Djarmode=layertools -jar /build/libs/*.jar extract

FROM gradle:8.10.2-jdk21
WORKDIR /app
COPY --from=builder source/dependencies/ ./
COPY --from=builder source/spring-boot-loader/ ./
COPY --from=builder source/snapshot-dependencies/ ./
COPY --from=builder source/application/ ./
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]