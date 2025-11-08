# Build stage
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# Copy source files
COPY Feedback.java FeedbackServer.java ./

# Compile Java sources
RUN javac Feedback.java FeedbackServer.java

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy compiled classes from builder
COPY --from=builder /build/*.class ./

# Copy static files
COPY index.html results.html login.html ./

# Expose port
EXPOSE 8080

# Run the server
CMD ["java", "FeedbackServer"]

