# Dune Draft — CLAUDE.md

Веб-застосунок для драфту фракцій у настільній грі Dune: Imperium 2019.

## Збірка і запуск

Проєкт використовує **Gradle** (Kotlin DSL). НЕ Maven.

```bash
./gradlew build        # зібрати
./gradlew bootRun      # запустити
./gradlew test         # тести
./gradlew compileJava  # тільки компіляція
```

## Стек

- Java 21
- Spring Boot 4.0.5
- Spring Data JPA + Hibernate
- H2 in-memory база даних (для MVP і розробки)
- Lombok
- Spring Boot Actuator

H2 консоль доступна на `/h2-console`, JDBC URL: `jdbc:h2:mem:dunedb`

## Структура пакетів

```
com.danish.dunedraft
├── config/       — DataInitializer (наповнення БД фракціями при старті)
├── controller/   — REST контролери
├── model/        — JPA entities та enum-и
├── repository/   — Spring Data репозиторії
└── service/      — бізнес-логіка
```

## Ключові домовленості

- `DraftSession` — `@Entity` з `UUID` як `@Id`. UUID = майбутній "код кімнати" для онлайн-режиму.
- `DraftStatus` (enum): `LOBBY` → `IN_PROGRESS` → `FINISHED`. Не використовувати boolean `isFinished`.
- `DraftStrategyType` (enum): фіксує метод драфту в сесії. Зараз тільки `RANDOM`.
- Для JPA entities — `@Getter @Setter @NoArgsConstructor` замість `@Data`, щоб уникнути проблем з `equals/hashCode` на ледачих колекціях.
- `Faction` — незмінна довідникова сутність. Наповнюється через `DataInitializer` при першому старті.

## Поточний стан (MVP)

- Реалізований: `Faction` entity, `FactionRepository`, `FactionService`, `FactionController` (GET /api/factions)
- В процесі: `DraftSession` entity, `DraftSessionRepository`, `DraftService`, `DraftController`
- Драфт проводиться з одного пристрою (single-device MVP)

## Roadmap розширення

1. `Player` entity (замість `numberOfPlayers: int`)
2. `DraftStrategy` interface + реалізації (Strategy Pattern для методів драфту)
3. `GameRecord` entity (логування завершених ігор)
4. WebSocket підтримка (онлайн-режим, UUID сесії = код кімнати)