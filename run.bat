start java -Dquarkus.http.port=8070 -jar app-authors/build/quarkus-app/quarkus-run.jar
start java -Dquarkus.http.port=8071 -jar app-authors/build/quarkus-app/quarkus-run.jar
start java -Dquarkus.http.port=8072 -jar app-authors/build/quarkus-app/quarkus-run.jar

start java -Dquarkus.http.port=8080 -jar app-books/build/quarkus-app/quarkus-run.jar
start java -Dquarkus.http.port=8081 -jar app-books/build/quarkus-app/quarkus-run.jar
rem start java -Dquarkus.http.port=8082 -jar app-books/build/quarkus-app/quarkus-run.jar

