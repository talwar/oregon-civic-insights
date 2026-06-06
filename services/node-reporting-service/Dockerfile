# ============================================================
# Oregon Reporting Service — INTENTIONALLY VULNERABLE DEMO
# Multi-stage build
# ============================================================

# ---- Build stage ----
FROM node:14-alpine AS build
WORKDIR /build
COPY package.json ./
RUN npm install --production
COPY server.js ./

# ---- Runtime stage ----
FROM node:14-alpine
WORKDIR /app
COPY --from=build /build/node_modules ./node_modules
COPY --from=build /build/server.js ./server.js
COPY --from=build /build/package.json ./package.json
EXPOSE 3000
CMD ["node", "server.js"]
