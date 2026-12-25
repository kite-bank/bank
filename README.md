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

Поки немає справжнього входу, усі ендпоінти відповідають 401. Для локальної розробки є профіль
`dev-auth`: демо-клієнти, курси й токени `Bearer dev.<РОЛЬ>.<userId>[.<customerId>]`, які **ніхто не
перевіряє**. Профіль тимчасовий: зникає разом із появою JWT.

```bash
SPRING_PROFILES_ACTIVE=dev-auth ./gradlew bootRun
```

## Що готове і що лишилося

Готовий рутинний CRUD: профіль, пошук клієнтів і KYC (`customers`), читання курсів (`fx`), тариф
(`transfers`), спільні `Money`, помилки й пагінація (`shared`). Решта — нижче, у порядку залежностей.
Форма запитів і відповідей: `web/src/api/index.ts` і `types.ts`; очікувану поведінку показує
`web/src/mocks/bank.ts`.

| Крок | Що зробити | Ендпоінти (`/api`) | Де складно |
| --- | --- | --- | --- |
| 1. auth | JWT і Spring Security замість `DevCurrentUserSource` | `POST /auth/login`, `/auth/refresh`, `/auth/logout` | хеш паролів, блокування після 5 спроб (429 + `Retry-After`), ротація refresh |
| 2. customers | Реєстрація, блокування | `POST /customers`, `/customers/{id}/block`, `/unblock` | клієнт і користувач в одній транзакції; подія заморожує рахунки |
| 3. auth: персонал | Співробітники | `GET`, `POST /auth/staff`, `POST /auth/staff/{id}/block`, `/unblock` | не лишити банк без адміна |
| 4. accounts | Рахунки | `GET`, `POST /accounts`, `GET /accounts/{id}`, `POST …/freeze`, `/unfreeze`, `/close` | машина станів, IBAN, гонка за ліміт у 5 рахунків |
| 5. ledger | Подвійний запис, сторно | `POST /operations/{id}/reversal`, `/test/incoming` | міграції, ролі БД, незмінність, блокування |
| 6. transfers | Переказ | `GET`, `POST /transfers`, `POST /transfers/preview`, `GET /transfers/limit` | `Idempotency-Key`, гонки за баланс і добовий ліміт |
| 7. fx | Котирування, спред, зовнішні курси | `POST /fx/quotes`, `GET`, `PUT /fx/settings` | одноразове котирування на 30 с, retry і circuit breaker |
| 8. cards | Картки | `GET`, `POST /cards`, `POST /cards/{id}/freeze`, `/unfreeze`, `/close` | шифрування PAN, hold → capture |
| 9. audit, notifications | Журнал, листи | `GET /audit` | outbox: зараз події `KycChanged` і `TariffChanged` ніхто не зберігає |
| 10. statements | Виписка | `GET /statements`, `/statements/analytics`, `/statements/export` | read-модель, індекси, PDF |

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
