# syntax=docker/dockerfile:1
# node-sass 4.14.1 only publishes a Linux x64 binding. The output is static;
# keep the runtime and the other build stage native to the target host.
ARG SASS_BUILD_PLATFORM=linux/amd64
FROM --platform=$SASS_BUILD_PLATFORM node:14.21.3-bullseye AS client-build
WORKDIR /build
COPY deploy/web/prepare-lock.js /tmp/prepare-lock.js
COPY front/cate-client/package.json front/cate-client/package-lock.json ./
RUN node /tmp/prepare-lock.js \
    && npm ci --ignore-scripts --no-audit --no-fund --registry=https://registry.npmjs.org \
    && node node_modules/node-sass/scripts/install.js
COPY front/cate-client/ ./
COPY front/account-rules.js /account-rules.js
ENV CATE_API_BASE=/api
RUN npm run build

FROM node:14.21.3-bullseye AS manage-build
WORKDIR /build
COPY deploy/web/prepare-lock.js /tmp/prepare-lock.js
COPY front/cate-manage/package.json front/cate-manage/package-lock.json ./
RUN node /tmp/prepare-lock.js \
    && npm ci --ignore-scripts --no-audit --no-fund --registry=https://registry.npmjs.org
COPY front/cate-manage/ ./
COPY front/account-rules.js /account-rules.js
ENV CATE_API_BASE=/api
RUN npm run build

FROM nginx:1.28-alpine
COPY deploy/web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=client-build /build/dist/ /usr/share/nginx/html/client/
COPY --from=manage-build /build/dist/ /usr/share/nginx/html/admin/
EXPOSE 8081
