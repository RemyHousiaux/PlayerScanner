# ---------- Étape 1 : l'usine (construit dist/) ----------
FROM node:22-alpine AS build
WORKDIR /app

# D'abord les fichiers de dépendances seuls (même astuce de cache que pour Maven)
COPY package.json package-lock.json ./
RUN npm ci

# Ensuite le code, puis la construction du site
COPY . .
RUN npm run build

# ---------- Étape 2 : le produit fini (nginx + les fichiers du site) ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
