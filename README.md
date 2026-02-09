# Intihal App (Demo)

Spring Boot 3.x tabanli, intihal tespiti icin demo backend iskeleti.
MongoDB + Elasticsearch + Redis + Spring Batch entegrasyonlarini icerir.

## Gereksinimler
- Java 17
- Maven
- Docker Desktop

## Hizli Baslatma (Docker)
```bash
cd /Users/dogacgulacan/Desktop/intihal-app
docker-compose up -d --build
```

Uygulama: `http://localhost:8080`

## Lokal Calistirma (Maven)
```bash
cd /Users/dogacgulacan/Desktop/intihal-app
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

## Ornek API Cagrilari
```bash
curl -X POST "http://localhost:8081/api/documents/ingest" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Doc",
    "author": "Tester",
    "content": "This is a test content.",
    "sourceType": "demo"
  }'
```

```bash
curl "http://localhost:8081/api/documents/search?q=test&limit=5"
```

## Batch Ingest (CSV)
Ornek dosya: `data/ingest/documents.csv`

```bash
cd /Users/dogacgulacan/Desktop/intihal-app
mvn -q -DskipTests package

java -jar target/intihal-app-0.0.1-SNAPSHOT.jar \
  --spring.main.web-application-type=NONE \
  --intihal.batch.run-on-startup=true \
  --intihal.batch.input-path=/Users/dogacgulacan/Desktop/intihal-app/data/ingest/documents.csv \
  --intihal.batch.input-type=csv
```

Kontrol:
```bash
curl "http://localhost:9200/documents/_count"
```

## Cache Davranisi (Analysis)
```bash
curl "http://localhost:8081/api/documents/analysis?documentId=demo-1&content=This%20is%20a%20sample%20content"
curl "http://localhost:8081/api/documents/analysis?documentId=demo-1&content=This%20is%20a%20sample%20content"
```
Iki cagrinin ayni sonucu donmesi cache'in calistigini gosterir.

## Notlar
- `target/` ve `.jar` dosyalari `.gitignore` icindedir.
- `DocumentMapperManual` MapStruct olmadiginda fallback olarak kullanilir.
