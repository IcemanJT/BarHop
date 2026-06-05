# ── Stage 1: Build ─────────────────────────────────────────────────
FROM node:20-alpine AS build

WORKDIR /app

# Install dependencies first (layer cache — re-run only when package*.json changes).
COPY package*.json ./
RUN npm ci --silent

# Build the production bundle
COPY . .
RUN npm run build

# ── Stage 2: Serve ──────────────────────────────────────────────────
FROM nginx:1.27-alpine AS runtime

# Copy compiled assets from the build stage
COPY --from=build /app/dist /usr/share/nginx/html

# Replace default nginx config with our SPA + proxy config
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 5173

CMD ["nginx", "-g", "daemon off;"]
