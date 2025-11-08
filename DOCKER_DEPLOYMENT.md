# Docker Deployment Guide

This guide explains how to deploy the Course Feedback Collector application using Docker.

## Prerequisites

- Docker installed on your system
- Docker Compose installed (usually comes with Docker Desktop)

## Quick Start

### Option 1: Using Docker Compose (Recommended)

1. **Build and run the container:**
   ```bash
   docker-compose up -d
   ```

2. **View logs:**
   ```bash
   docker-compose logs -f
   ```

3. **Stop the container:**
   ```bash
   docker-compose down
   ```

4. **Access the application:**
   - Open your browser and navigate to: `http://localhost:8080/login.html`

### Option 2: Using Docker directly

1. **Build the Docker image:**
   ```bash
   docker build -t course-feedback-collector .
   ```

2. **Run the container:**
   ```bash
   docker run -d -p 8080:8080 --name feedback-server course-feedback-collector
   ```

3. **View logs:**
   ```bash
   docker logs -f feedback-server
   ```

4. **Stop the container:**
   ```bash
   docker stop feedback-server
   docker rm feedback-server
   ```

## Useful Commands

### Docker Compose
- `docker-compose up -d` - Start in detached mode
- `docker-compose up` - Start and view logs
- `docker-compose down` - Stop and remove containers
- `docker-compose restart` - Restart the service
- `docker-compose logs -f` - Follow logs
- `docker-compose ps` - Check container status

### Docker
- `docker ps` - List running containers
- `docker images` - List all images
- `docker logs <container-name>` - View container logs
- `docker exec -it <container-name> sh` - Access container shell

## Troubleshooting

1. **Port already in use:**
   - Change the port mapping in `docker-compose.yml` (e.g., `"8081:8080"`)

2. **Container won't start:**
   - Check logs: `docker-compose logs` or `docker logs <container-name>`
   - Verify Docker is running: `docker ps`

3. **Changes not reflected:**
   - Rebuild the image: `docker-compose build --no-cache`
   - Then restart: `docker-compose up -d`

## Accessing the Application

Once the container is running, access:
- **Login Page:** http://localhost:8080/login.html
- **Feedback Form:** http://localhost:8080/index.html
- **Results Page:** http://localhost:8080/results.html

