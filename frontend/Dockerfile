# Stage 1: Build the React + Vite app
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json* ./
RUN --mount=type=cache,target=/root/.npm \
    npm install --no-audit --no-fund --prefer-offline \
    --fetch-retries=5 --fetch-retry-mintimeout=5000 --fetch-retry-maxtimeout=30000

COPY . .
RUN npm run build

# Stage 2: Serve static bundle with Nginx
FROM nginx:1.27-alpine
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
