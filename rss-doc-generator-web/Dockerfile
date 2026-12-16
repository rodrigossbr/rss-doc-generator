# Stage 1: Build Angular application
FROM node:24-alpine AS builder
WORKDIR /app

ARG BUILD_CONFIG=prod

COPY package.json package-lock.json .npmrc ./
RUN npm ci --userconfig=.npmrc

COPY . .
RUN npx ng build --configuration=${BUILD_CONFIG}

# Stage 2: Serve static SPA with Nginx
FROM nginx:1.27-alpine AS runtime
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist/rss-doc-generator-web/browser /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
