# NFT marketplace

Users sign up, get 100 demo coins, and create, buy and sell NFTs. The coins and NFTs are stored in the app's own
database. There is no blockchain and no real money.

- `backend/`: Java 21, Spring Boot, Maven. REST API on port 8080.
- `frontend/`: React, Vite. Development site on port 5173.

## Run it

You need Java 21, Maven 3.6.3+ and Node.js 22.12+.

| Where | Command | What it does |
|---|---|---|
| `backend` | `mvn clean package` | Runs the tests and builds `target/nft-marketplace-1.0.0.jar` |
| `backend` | `java -jar target/nft-marketplace-1.0.0.jar` | Starts the API |
| `frontend` | `npm install` | Downloads the packages |
| `frontend` | `npm run dev` | Starts the site at http://localhost:5173 |
| `frontend` | `npm run build` | Builds the production site into `dist/` |

In production, serve `frontend/dist` from a web server such as Nginx and forward `/api` to the backend.

## Run it with Docker Compose

Build both parts first, because the images package the finished files:

```bash
(cd backend && mvn -B clean package)
(cd frontend && npm ci && npm run build)
```

Copy `.env.example` to `.env`, fill in both values, then start everything:

```bash
docker compose up -d --build
```

The site is at http://localhost. `docker compose down` stops it and keeps the data.

## Settings for production

By default the data lives in memory and is lost on restart. Set these environment variables on the backend:

| Variable | Example |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://db-host:5432/nft` |
| `SPRING_DATASOURCE_USERNAME` | `nft` |
| `SPRING_DATASOURCE_PASSWORD` | your database password |
| `JWT_SECRET` | a random text of 32 or more characters, the same on every server |

Never commit the real values to GitHub.

## Monitoring

- Health check: `/actuator/health`
- Prometheus metrics: `/actuator/prometheus`, including `nft_sales_total`

Keep `/actuator` private: do not forward it from the public web server.
