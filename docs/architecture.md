# AgroKG Architecture Notes

## Текущий срез

Текущий репозиторий содержит один запускаемый процесс:

```text
Browser UI -> Java HTTP server -> In-memory repository
```

Фактические файлы:

- `src/main/java/kg/agro/App.java` — HTTP server, REST routing, static file serving.
- `src/main/java/kg/agro/AgroRepository.java` — демо-данные, фильтрация, создание записей.
- `src/main/java/kg/agro/Json.java` — минимальная JSON-сериализация и парсинг flat JSON objects.
- `public/index.html`, `public/styles.css`, `public/app.js` — визуальная часть.

## Соответствие локальному плану

В `C:\Users\kutma\Downloads\java-learning-plan-bishkek.md` для AgroKG перечислены: Farmer Service, Market Service, Weather/IoT Service, погодные рекомендации, маркетплейс, земельные участки и регионы. MVP покрывает эти доменные области в одном процессе, чтобы сначала получить работающий интерфейс и API.

## Целевая структура следующего этапа

```text
agrokg/
  farmer-service/        Kotlin + PostgreSQL
  market-service/        Java + MongoDB
  weather-service/       Kotlin + Redis + external weather API adapter
  api-gateway/           Spring Cloud Gateway
  web-client/            Frontend application
  deploy/k8s/            Kubernetes manifests
  deploy/helm/           Helm chart
```

Это целевая структура из учебного плана, а не текущее состояние репозитория.
