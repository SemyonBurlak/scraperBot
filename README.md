![Build](https://github.com/central-university-dev/backend-academy-2025-spring-template/actions/workflows/build.yaml/badge.svg)

# Link Tracker

<!-- этот файл можно и нужно менять -->

Проект сделан в рамках курса Академия Бэкенда.

Приложение для отслеживания обновлений контента по ссылкам.
При появлении новых событий отправляется уведомление в Telegram.

Проект написан на `Java 23` с использованием `Spring Boot 3`.

Проект состоит из 2-х приложений:
* Bot
* Scrapper

Для работы требуется БД `PostgreSQL`. Присутствует опциональная зависимость на `Kafka`.

Для дополнительной справки: [HELP.md](./HELP.md)

Для запуска проекта:
1. Скомпилировать проект

Windows:

```
.\mvnw.cmd clean install -DskipTests
```

Unix:

```
mvnw clean install -DskipTests
```

2. Поднять БД и запустить миграции

```
docker-compose up
```

3. Запустить проект (выполнить команды)

Windows:

```
java -jar .\bot\target\bot-1.0.jar
java -jar .\scrapper\target\scrapper-1.0.jar
```

Unix:

```
java -jar bot/target/bot-1.0.jar
java -jar scrapper/target/scrapper-1.0.jar
```

