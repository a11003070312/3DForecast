# 3D Forecast System

## Project Overview
A rigorous, reproducible, and falsifiable 3-digit historical data statistical analysis and prediction system.

## Prerequisites
- Java 17+ (Proposal recommends 21, project configured for 17 compatible)
- Maven 3.9+
- MySQL 8.0+

## Setup & Run

1. **Database Setup**:
   Create a MySQL database named `lottery_stats`.
   Update `src/main/resources/application.yml` with your database credentials.

2. **Build**:
   ```bash
   mvn clean package
   ```

3. **Run**:
   ```bash
   java -jar target/lottery-stats-0.0.1-SNAPSHOT.jar
   ```

4. **Access**:
   Open browser at `http://localhost:8080`

## Deployment
Use Docker Compose:
```bash
docker-compose up -d
```
