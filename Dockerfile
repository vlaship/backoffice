### Build stage
# Builder gradle
FROM gradle:jdk27-alpine AS builder

# Set the working directory inside the container
WORKDIR /tmp

# Copy the source code into the container
COPY . .

# Build
RUN gradle clean :backoffice-app:processAot :backoffice-app:bootJar -x test --no-daemon

# Extract the layers
RUN java -Djarmode=tools -jar backoffice-app/build/libs/backoffice-app.jar extract \
    --layers --destination extracted

### Run stage
# Create a minimal production image
FROM azul/zulu-openjdk-alpine:27-jre-headless

# Set the working directory inside the container
WORKDIR /app

# Set the working directory inside the container
COPY --from=builder /tmp/extracted/dependencies/ ./
COPY --from=builder /tmp/extracted/snapshot-dependencies/ ./
COPY --from=builder /tmp/extracted/spring-boot-loader/ ./
COPY --from=builder /tmp/extracted/application/ ./

# Run the binary when the container starts
# jarmode=tools extracts a plain executable jar whose manifest Class-Path points
# at lib/, so it is launched directly rather than through JarLauncher.
ENTRYPOINT ["java", "-jar", "backoffice-app.jar"]
