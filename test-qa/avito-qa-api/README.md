# Avito QA Internship API Tests (Java)

## Запуск
1. `git clone ... && cd repo`
2. `mvn clean test` (запуск тестов)
3. `mvn allure:serve` (отчёт Allure)

## Структура
- `TESTCASES.md` — ручные кейсы с техниками тест-дизайна
- `BUGS.md` — найденные дефекты
- `src/test/java/...` — автотесты

## Просмотр отчёта Allure
1. `mvn clean test`
2. `mvn allure:serve`
3. Отчёт откроется автоматически в браузере. Содержит шаги, request/response JSON, severity и ссылки на тест-кейсы.

## Стек
Java 17, JUnit 5, RestAssured, Allure, Maven