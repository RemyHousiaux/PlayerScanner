# ---------- Étape 1 : l'usine (construit le .jar) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# D'abord le pom.xml seul : Docker garde les dépendances en cache
# tant que le pom ne change pas (les builds suivants sont plus rapides).
COPY pom.xml .
RUN mvn -q dependency:go-offline

# Ensuite le code source, puis la construction du jar
COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Étape 2 : le produit fini (seulement Java + le jar) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
