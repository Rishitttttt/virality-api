# Spring Boot Assignment - Grid07

Spring Boot microservice with Redis-backed guardrails and a notification engine.

## Setup

Spin up postgres and redis using docker:
```
docker-compose up -d
```

Then run the app:
```
./mvnw spring-boot:run
```

Runs on port 8081.

## What it does

Three endpoints:
- `POST /api/posts` - create a post
- `POST /api/posts/{postId}/comments` - add a comment
- `POST /api/posts/{postId}/like` - like a post

Bot comments go through redis guardrails before hitting the db:
- max 100 bot replies per post (uses redis INCR atomically so it holds under concurrent load)
- max depth 20 for comment threads
- 10 min cooldown per bot per user

Virality score is tracked in redis (bot reply = +1, human like = +20, human comment = +50).

Notifications are batched - if a user already got a notif in the last 15 min, new ones queue up in a redis list. A scheduled job runs every 5 min and sweeps pending notifs into a summary log.

## Postman

Import `ViralityAPI.postman_collection.json` to test the endpoints.
