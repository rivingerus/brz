# STAGE 1: Angular kompilieren.
FROM node:22-bookworm-slim AS build

WORKDIR /app

# Kopiert die Paketdefinitionen separat,
# um npm-Abhängigkeiten cachen zu können.
COPY package.json package-lock.json ./

# Installiert exakt die im Lockfile
# definierten Abhängigkeitsversionen.
RUN npm ci

# Kopiert den restlichen Angular-Quellcode.
COPY . .

# Erzeugt einen optimierten Production Build.
RUN npm run build -- --configuration production


# STAGE 2: Statische Dateien bereitstellen.
FROM nginx:alpine

# Ersetzt die Standardkonfiguration von Nginx.
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Übernimmt ausschließlich das kompilierte Frontend.
COPY --from=build \
    /app/dist/employment-frontend/browser/ \
    /usr/share/nginx/html/

# Dokumentiert den verwendeten HTTP-Port.
EXPOSE 80