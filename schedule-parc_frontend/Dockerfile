# syntax=docker/dockerfile:1

FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json* .npmrc ./
RUN npm ci

COPY . .

ARG KEYCLOAK_PUBLIC_URL=http://localhost:8284
ARG PORTAL_PUBLIC_URL=http://localhost:8284
ARG SYREV_FRONTEND_PUBLIC_URL=http://localhost:8284/syrev
ARG SYREV_BACKEND_PUBLIC_URL=http://localhost:8284
RUN sed -i "s|__KEYCLOAK_PUBLIC_URL__|${KEYCLOAK_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__PORTAL_PUBLIC_URL__|${PORTAL_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__SYREV_FRONTEND_PUBLIC_URL__|${SYREV_FRONTEND_PUBLIC_URL}|g" src/environments/environment.docker.ts && \
    sed -i "s|__SYREV_BACKEND_PUBLIC_URL__|${SYREV_BACKEND_PUBLIC_URL}|g" src/environments/environment.docker.ts

RUN npm run build -- --configuration=docker --base-href /syrev/

FROM nginx:1.27-alpine
COPY --from=build /app/dist/velzon /usr/share/nginx/html
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
