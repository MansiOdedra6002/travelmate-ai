# TravelMate AI – AI-Based Tourist Destination Recommendation System

A college Java mini-project: a full-stack travel discovery platform with a Spring Boot backend, MySQL database and a premium frontend.

## Tech Stack
- Java 17, Spring Boot 3.2, Spring MVC, Spring Data JPA, Maven
- MySQL 8 (database: `travelmate_ai`)
- Frontend: HTML5, CSS3, JavaScript, Bootstrap 5
- Leaflet + OpenStreetMap (maps), Chart.js (analytics)

## Prerequisites
- JDK 17+ (tested with JDK 21)
- Maven 3.8+
- MySQL 8 running on localhost:3306

## Database Setup
```sql
CREATE DATABASE travelmate_ai;
CREATE USER 'travelmate'@'localhost' IDENTIFIED BY 'travelmate123';
GRANT ALL PRIVILEGES ON travelmate_ai.* TO 'travelmate'@'localhost';
FLUSH PRIVILEGES;
```
Schema and seed data (48 destinations) are loaded automatically on startup from `src/main/resources/db/`.

## Configuration
Database credentials are configurable via environment variables:
- `DB_URL` (default: `jdbc:mysql://localhost:3306/travelmate_ai?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`)
- `DB_USERNAME` (default: `travelmate`)
- `DB_PASSWORD` (default: `travelmate123`)

## Run
```bash
mvn spring-boot:run
```
The app starts on http://localhost:8081

## REST APIs
- GET  /api/destinations
- GET  /api/destinations/{id}
- GET  /api/destinations/search?keyword=&category=&weather=&maxBudget=
- GET  /api/destinations/popular
- GET  /api/destinations/categories
- GET  /api/destinations/stats
- POST /api/recommendations/generate  (body: PreferenceRequest)
- GET  /api/recommendations/history?userId=
- POST /api/itineraries/generate      (body: ItineraryRequest)
- GET  /api/itineraries?userId=
- GET  /api/itineraries/destination/{id}
- GET  /api/saved?userId=
- POST /api/saved/{destinationId}?userId=
- DELETE /api/saved/{destinationId}?userId=
- GET  /api/saved/check/{destinationId}?userId=

## Build
```bash
mvn clean package
java -jar target/travelmate-ai-1.0.0.jar
```

## Pages
- / (Home)
- /explore.html (Explore)
- /finder.html (AI Destination Finder)
- /results.html (Recommendations)
- /destination.html?id= (Details)
- /planner.html (My Trips)
- /about.html (About)
## Deploy (Render + MySQL)

This app is a Java/Spring Boot service with MySQL, so it can't run on Vercel (which only hosts static sites / Node/Python/Go/Ruby serverless functions). Use Render instead:

1. Create a free MySQL database (e.g. Aiven free tier or PlanetScale) and note its host/user/password.
2. Go to https://render.com → New → Blueprint → connect the GitHub repo `MansiOdedra6002/travelmate-ai`. Render reads `render.yaml`.
3. In the Render dashboard, set the env vars: `DB_URL` (jdbc:mysql://HOST:PORT/travelmate_ai?useSSL=true&serverTimezone=UTC), `DB_USERNAME`, `DB_PASSWORD`.
4. Deploy. Render builds the Docker image and gives you a public URL like `https://travelmate-ai.onrender.com`.

The schema and 48 destinations are auto-created on first boot (idempotent).
