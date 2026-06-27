# Stage 1: Build Front Office
FROM node:18 AS build-front
WORKDIR /app
COPY EZ-Front_Office/package*.json ./
RUN npm install --legacy-peer-deps
COPY EZ-Front_Office/ ./
RUN npx ng build --configuration production

# Stage 2: Build Back Office
FROM node:18 AS build-back
WORKDIR /app
COPY EZ-Back_Office/package*.json ./
RUN npm install --legacy-peer-deps
COPY EZ-Back_Office/ ./
RUN npx ng build --configuration production --base-href=/backoffice/

# Stage 3: Serve with Nginx
FROM nginx:alpine
# Utiliser le shell par défaut (sh) qui est suffisant pour les opérations suivantes

COPY nginx.conf /etc/nginx/nginx.conf

# On copie le dossier dist global depuis les builders
COPY --from=build-front /app/dist/front-office /tmp/front-office
COPY --from=build-back /app/dist/ez-learning-app /tmp/ez-learning-app

# On déplace les fichiers au bon endroit en gérant le dossier 'browser' si c'est Angular 17+
RUN mkdir -p /usr/share/nginx/html/backoffice && \
    if [ -d "/tmp/front-office/browser" ]; then \
        mv /tmp/front-office/browser/* /usr/share/nginx/html/; \
    else \
        mv /tmp/front-office/* /usr/share/nginx/html/; \
    fi && \
    if [ -d "/tmp/ez-learning-app/browser" ]; then \
        mv /tmp/ez-learning-app/browser/* /usr/share/nginx/html/backoffice/; \
    else \
        mv /tmp/ez-learning-app/* /usr/share/nginx/html/backoffice/; \
    fi

EXPOSE 4200
CMD ["nginx", "-g", "daemon off;"]
