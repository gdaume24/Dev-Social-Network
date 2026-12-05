# Front Angular : compilé avec Node, puis servi par nginx (qui relaie aussi /api vers le back-end).
FROM node:22-alpine AS build
WORKDIR /build
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npx ng build --configuration production \
 && OUT=$(dirname "$(find dist -name 'index*.html' | head -1)") && cp -r "$OUT" /build/site \
 && { [ -f /build/site/index.html ] || mv /build/site/index.csr.html /build/site/index.html; }

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /build/site /usr/share/nginx/html
EXPOSE 80
