# Kite Bank

Навчальний необанк: модульний моноліт на Java 25, Spring Boot 4 і Spring Modulith.
Документація, роадмап і ADR — у репозиторії [kite-bank/docs](https://github.com/kite-bank/docs/tree/main/bank).

## Запуск

Потрібна лише JDK 25: Gradle wrapper завантажить потрібну версію Gradle сам.

```bash
./gradlew build     # компіляція й тести
./gradlew bootRun   # застосунок на http://localhost:8080
```

## Структура

Кореневий пакет — `ua.kite.bank`; кожен модуль — пакет `ua.kite.bank.<модуль>`
([ADR-001](https://github.com/kite-bank/docs/blob/main/bank/adr/001-modular-monolith.md)).
