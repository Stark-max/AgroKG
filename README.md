# AgroKG

AgroKG здесь реализован как локальный MVP: Java HTTP backend без внешних зависимостей, REST API и адаптивный web-интерфейс в `public`.

## Источник требований

Локальный файл `C:\Users\kutma\Downloads\java-learning-plan-bishkek.md` описывает проект 5 «AgroKG» как AgriTech-платформу с тремя направлениями: профили фермеров и земельные участки, маркетплейс продукции, погодные данные и рекомендации. В этом репозитории реализован первый проверяемый срез этих требований.

## Что уже работает

- `GET /api/summary` — сводка по демо-данным.
- `GET /api/farmers`, `POST /api/farmers` — список и добавление фермеров.
- `GET /api/fields`, `POST /api/fields` — список и добавление участков.
- `GET /api/listings`, `POST /api/listings` — маркетплейс предложений.
- `GET /api/weather/recommendations` — демо-рекомендации по регионам.
- `/` — визуальный интерфейс AgroKG.

Данные сейчас хранятся в памяти процесса. После перезапуска приложения добавленные через UI записи сбрасываются.

## Запуск

Требуется установленный JDK с `javac` и `java`.

```powershell
.\scripts\run.ps1
```

После запуска открой:

```text
http://127.0.0.1:8090
```

Порт можно передать первым аргументом:

```powershell
.\scripts\run.ps1 8090
```

## Проверка API

```powershell
curl.exe http://127.0.0.1:8090/api/health
curl.exe http://127.0.0.1:8090/api/summary
curl.exe http://127.0.0.1:8090/api/farmers
```

## Структура

```text
public/                 web-интерфейс и локальные ассеты
src/main/java/kg/agro/  Java backend и in-memory слой данных
scripts/                PowerShell сборка и запуск
docs/                   архитектурные заметки
```

## Не реализовано в этом MVP

PostgreSQL, MongoDB, Redis, Kafka, RabbitMQ, GraphQL, Kubernetes, Prometheus/Grafana и ELK пока не подключены. Эти пункты есть в учебном плане AgroKG, но в текущем коде они не реализованы; это следующий этап.
