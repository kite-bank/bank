# Kite Bank

[![CI](https://github.com/kite-bank/bank/actions/workflows/ci.yml/badge.svg)](https://github.com/kite-bank/bank/actions/workflows/ci.yml)

Навчальний необанк: модульний моноліт на Java 25, Spring Boot 4 і Spring Modulith.
Документація, роадмап і ADR — у репозиторії [kite-bank/docs](https://github.com/kite-bank/docs/tree/main/bank).

## Запуск

Потрібні JDK 25 і Docker. Gradle wrapper завантажить потрібну версію Gradle сам.

```bash
docker compose up -d --wait   # Postgres 18 на localhost:5432 (БД, логін і пароль: kite)
./gradlew bootRun             # застосунок на http://localhost:8080, Flyway накочує міграції
./gradlew build               # компіляція й тести; тести самі піднімають Postgres (Testcontainers)
docker compose down           # зупинити; `down -v` — ще й стерти дані
```

Підключення до іншої бази: змінні `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## CI

GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) на кожен PR і пуш у `main`
запускає `./gradlew build` на JDK 25 — ті самі тести з Testcontainers, що й локально.
PR у `main` мерджиться лише із зеленою перевіркою `build`.

## Міграції

Flyway, файли в `src/main/resources/db/migration`: `V<номер>__<опис>.sql`.
Застосовану міграцію не редагуємо: будь-яка зміна схеми — новий файл.

## Структура

Кореневий пакет — `ua.kite.bank`; кожен модуль — пакет `ua.kite.bank.<модуль>`
([ADR-001](https://github.com/kite-bank/docs/blob/main/bank/adr/001-modular-monolith.md)).
