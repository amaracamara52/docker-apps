FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json* .npmrc ./
RUN npm ci

COPY . .

ARG KEYCLOAK_PUBLIC_URL=http://192.168.4.143:8284
ARG PORTAL_PUBLIC_URL=http://192.168.4.143:8284
ARG SYREV_FRONTEND_PUBLIC_URL=http://192.168.4.143:8284/syrev
ARG SYREV_BACKEND_PUBLIC_URL=http://192.168.4.143:8284
RUN sed -i "s|__KEYCLOAK_PUBLIC_URL__|${KEYCLOAK_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__PORTAL_PUBLIC_URL__|${PORTAL_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__SYREV_FRONTEND_PUBLIC_URL__|${SYREV_FRONTEND_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__SYREV_BACKEND_PUBLIC_URL__|${SYREV_BACKEND_PUBLIC_URL}|g" src/environments/environment.docker.ts

ARG BUILD_ID=dev
RUN sed -i "s|__BUILD_ID__|${BUILD_ID}|g" src/index.html

RUN npm run build -- --configuration=docker --base-href /syrev/

FROM nginx:1.27-alpine
RUN apk add --no-cache curl
COPY --from=build /app/dist/velzon /usr/share/nginx/html
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
HEALTHCHECK --interval=10s --timeout=5s --retries=12 --start-period=30s \
  CMD curl -sf http://127.0.0.1/ >/dev/null || exit 1
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
