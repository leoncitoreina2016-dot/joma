PONPAPERConnect - Starter Kit
=============================

Continguts:
- frontend/: fitxers HTML/CSS/JS estàtics per a la interfície (obrir index.html amb Live Server)
- backend/: esquelet Maven per a un servlet Java (construir amb Maven i desplegar a Tomcat)
- sql/schema.sql: script per crear la base de dades i taules inicials

Instruccions ràpides:

1) Crear la base de dades i les taules
   - Obre terminal MySQL i executa:
     mysql -u root -p < sql/schema.sql
   - Ajusta l'usuari/contrassenya segons el teu entorn.

2) Provar el frontend localment
   - Obre Visual Studio Code, instal·la l'extensió "Live Server".
   - Obre la carpeta frontend/ i llança Live Server sobre index.html.

3) Construir i desplegar el backend (Tomcat)
   - Obre la carpeta backend/
   - Ajusta src/main/resources/db.properties amb les credencials adequades.
   - Compila el projecte amb Maven:
     mvn clean package
   - Copia target/ponpaper-backend-1.0-SNAPSHOT.war a $TOMCAT_HOME/webapps/
   - Inicia Tomcat i visita: http://localhost:8080/ponpaper-backend-1.0-SNAPSHOT/api/hello

4) Integració frontend-backend
   - Quan el backend estigui desplegat, crida l'API des del frontend (fetch('/ponpaper-backend-1.0-SNAPSHOT/api/...')).
   - Recomanat: configurar un proxy o CORS per a desenvolupament si cal.

Notes de seguretat i millores:
- No guardis contrasenyes en text pla; utilitza bcrypt per a hash de contrasenyes.
- Implementa HTTPS en producció i restrictius permisos a la BD.
- Fes còpies de seguretat periòdiques i assegura la política GDPR en la recollida de dades.
