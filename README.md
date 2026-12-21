# Payment system - учебный проект
___
## Краткое описание
Учебный проект, представляющий эмулятор работы платежной системы. Позволяет: регистрировать новых пользователей, 
изменять существующих, вести историю изменений, производить вход, создавать кошельки, осуществлять переводы, выводы и 
пополнения средств, а также уведомлять пользователей.
<br><br>
Создано в рамках онлайн-школы [PROSELYTE](https://education.proselyte.net/school/courses). Учебный руководитель: [Евгений Сулейманов](https://github.com/proselytear).
___
## Оглавление <a id="table_of_content"></a>
* [Используемые технологии](#cyberchrome)
* [Архитектура](#architecture)
  *  [Диаграммы](#diagrams)
* [Состав сервисов](#services)
  * [Краткое описание компонентов системы](#components_short_description)
  * [individuals-api](#individuals_api_service)
  * [person-service](#person_service)
  * [currency-rate-service](#currency_rate_service)
  * [transaction-service](#transaction_service)
  * [wallet-service](#wallet_service)
  * [payment-service](#payment_service)
  * [fake-payment-provider-service](#fake_payment_provider_service)
  * [webhook-service](#webhook_service)
  * [notification-service](#notification_service)
* [API](#api)
* [Конфигурация](#configuration)
* [Сборка](#build)
* [Тестирование](#test)
  * [Ручное](#manualtest)
  * [Автоматическое](#autotest)
* [Запуск](#start)
* [Текущее состояние проекта](#current_state)
* [Комментарии](#comments)
* [Использование ИИ](#aiusing)
___
## Используемые технологии <a id="cyberchrome"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

|Технология|Название|
|------|----------|
|Язык|Java 27|
|Каркас|Spring Boot 4.1.2|
|HTTP-контракт|OpenAPI 3.1.0|
|Базы данных|PostgreSQL<br> H2|
|Миграции|Flyway|
|Шардирование|Shardingsphere|
|ORM|Hibernate|
|Метрики|Spring Boot Actuator<br> Prometheus|
|Трассировки|OpenTelemetry<br> Zipkin|
|Логи|Logstash Logback<br> Loki|
|Визуализация|Grafana|
|Тесты|JUnit<br> Mockito<br> Wiremock<br> Testcontainers|
|Хранение артефактов|Nexus|
|Сборка|Gradle |
|Запуск|Docker|
|Учетные записи и токены доступа|Keycloak|
|Диаграммы|UML<br> C4|
|События|Kafka|
|Формат ошибок|RFC 9457 (Problem Details)|
|Вызовы между сервисами|HTTP Service Clients поверх RestClient|
___
## Архитектура <a id="architecture"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

### Диаграммы <a id="diagrams"></a>
#### Диаграммы системы (C4)
|Наименование|Диаграмма|
|------------|---------|
|C4-диаграмма системы|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/system/system-container-diagram.puml)|

#### Диаграммы модулей (C4 / UML)
|Порядковый номер модуля|Разрабатываемый в рамках модуля сервис|UML-диаграммы модуля|C4-диаграммы модуля|
|------|----------------------|------|-------------------|
|#1|[individuals-api](https://github.com/U-235-92/payment-system/tree/master/individuals-api)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-1)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-1/individuals-api-component-diagram.puml)|
|#2|[person-service](https://github.com/U-235-92/payment-system/tree/master/person-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-2)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-2/person-service-component-diagram.puml)|
|#3|[transaction-service](https://github.com/U-235-92/payment-system/tree/master/transaction-service)<br> [wallet-service](https://github.com/U-235-92/payment-system/tree/master/wallet-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-3)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-3/transaction-service-component-diagram.puml) <br>[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-3/wallet-service-component-diagram.puml)|
|#4|[currency-rate-service](https://github.com/U-235-92/payment-system/tree/master/currency-rate-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-4)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-4/currency-rate-service-component-diagram.puml)|
|#5|[fake-payment-provider-service](https://github.com/U-235-92/payment-system/tree/master/fake-payment-provider-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-5)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-5/fake-payment-provider-service-component-diagram.puml)|
|#6|[payment-service](https://github.com/U-235-92/payment-system/tree/master/payment-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-6)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-6/payment-service-component-diagram.puml)|
|#7|[webhook-service](https://github.com/U-235-92/payment-system/tree/master/webhook-service)|[ссылка](https://github.com/U-235-92/payment-system/tree/master/_diagrams/module-7)|[ссылка](https://github.com/U-235-92/payment-system/blob/master/_diagrams/module-7/webhook-service-component-diagram.puml)|
|#8|[notification-service]()|||
___
## Состав сервисов <a id="services"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

### Краткое описание компонентов системы <a id="components_short_description"></a>

|Сервис|Порт|Краткое описание|
|------|----|----------------|
|keycloak|8080|Хранение учетных записей и паролей, выдача токенов доступа и токенов обновления|
|nexus|8079|Хранилище артефактов|
|prometheus|9090|Хранилище метрик|
|loki|3100|Хранилище логов|
|grafana|3000|Визуализация метрик, отслеживание логов, контроль работоспособности системы|
|zipkin|9411|Сбор и хранение трассировок|
|otel-collector|4318|Обработка, хранение и экспорт телеметрии|
|individuals-api|8081|Оркестрация запросов в систему. Единственная точка взаимодействия с системой. Не хранит данные, проверяет токен доступа, маршрутизирует запросы, работает с Keycloak |
|person-service|8082|Ведение учета персональных данных профилей пользователй, а также отслеживание истории изменений|
|transaction-service|8083|Прием, хранение и обработка транзакций|
|wallet-service|8084|Управление кошельками и операции над ними|
|currency-rate-service|8085|Хранение актуальных курсов валют, информации о поставщиках валют и самих валютах, связь с внешним сервисом куросв валют|
|fake-payment-provider-service|8086|Эмулятор внешнего платежного провайдера. Принимает платежи и выплаты, отправляет уведомления в вебхук|
|payment-service|8087|Хранение доступных методов оплаты, отправка запросов на создание платежей и выплат эмулятору внешнего платежного провайдера|
|webhook-service|8088|Прием вебхук-уведомлений от эмулятора внешнего платежного провайдера, проверка подписи, публикация событий|
|notification-service|8089|Отправка уведомлений пользователям, а также писем о регистрации|

### individuals-api <a id="individuals_api_service"></a>
Раздел в процессе разработки

### person-service <a id="person_service"></a>
Раздел в процессе разработки

### currency-rate-service <a id="currency_rate_service"></a>
Раздел в процессе разработки

### transaction-service <a id="transaction_service"></a>
Раздел в процессе разработки

### wallet-service <a id="wallet_service"></a>
Раздел в процессе разработки

### payment-service <a id="payment_service"></a>
Раздел в процессе разработки

### fake-payment-provider-service <a id="fake_payment_provider_service"></a>
Раздел в процессе разработки

### webhook-service <a id="webhook_service"></a>
Раздел в процессе разработки

### notification-service <a id="notification_service"></a>
Раздел в процессе разработки
___
## API <a id="api"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

### currency-rate-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/currency-rate/get-rate|GET|Код исходной валюты, код целевой валюты, идентификатор поставщика курсов валют, дата курса валюты, токен доступа|Ответ с информацией о курсе между двумя валютами|Получение курса между исходной и целевой валютами на указанную дату/время. Если поставщик не указан, возвращается средний курс по всем доступным поставщикам|
|/api/v1/currency-rate/get-currencies|GET|Токен доступа|Ответ со списком поддерживаемых валют|Получение списка поддерживаемых валют|
|/api/v1/currency-rate/get-rate-providers|GET|Токен доступа|Ответ со списком поставщиков курсов валют|Получение списка поставщиков курсов валют|
|/api/v1/currency-rate/get-currency-info/{code}|GET|Трехбуквенный код валюты, токен доступа|Ответ с информацией о заданной валюте|Получение актуальной информации по заданному коду валюты|
|/api/v1/currency-rate/get-rate-provider-info/{code}|GET|Код поставщика курсов валют, токен доступа|Ответ с информацией о заданном поставщике курсов валют|Получение актуальной информации по заданному коду поставщика курсов валют|

### fake-payment-provider-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/transactions/create|POST|Запрос на создание транзакции, данные базовой авторизации мерчанта|Ответ с информацией о созданной транзакции|Создание новой транзакции|
|/api/v1/transactions/list-on-period|GET|Дата начала периода, дата окончания периода, данные базовой авторизации мерчанта|Ответ со списком информации о транзакциях за заданный период|Получение списка транзакций за заданный период|
|/api/v1/transactions/info/{id}|GET|UUID транзакции, данные базовой авторизации мерчанта|Ответ с информацией о заданной транзакции|Получение информации о транзакции по ее UUID|
|/api/v1/payouts/create|POST|Запрос на создание выплаты, данные базовой авторизации мерчанта|Ответ с информацией о созданной выплате|Создание новой выплаты|
|/api/v1/payouts/list-on-period|GET|Диапазон дат создания выплат (необязательно), данные базовой авторизации мерчанта|Ответ со списком информации о выплатах за заданный период|Получение списка выплат, опционально отфильтрованных по дате создания|
|/api/v1/payouts/info/{id}|GET|UUID выплаты, данные базовой авторизации мерчанта|Ответ с информацией о заданной выплате|Получение информации о выплате по ее UUID|

### individuals-api
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/token/refresh-token|POST|Запрос на обновление токена, токен доступа|Ответ с обновленными токеном доступа и токеном обновления|Обновление токена достпа и токена обновления|
|/api/v1/transaction/{type}/init|POST|Запрос на инициализацию транзакции, токен доступа|Ответ с информацией на запрос инициализации транзакции|Инициализация транзакции|
|/api/v1/transaction/{type}/confirm|POST|Запрос на подтверждение ранее инициализированной транзакции, токен доступа|Ответ c UUID подтвержденной транзакции|Подтверждение ранее инициализированной транзакции, начало ее обработки|
|/api/v1/transaction/{id}/status|GET|UUID подтвержденной транзакции, токен доступа|Ответ с актуальным статусом подтвержденной транзакции|Получение актуального статутса ранее подтвержденной транзакции по ее UUID|
|/api/v1/transactions|GET|UUID пользователя, UUID кошелька, тип платежа, статус транзакции, диапазон дат транзакции, начальная странца, число транзакций на странице, токен доступа |Ответ со списком информации о транзакциях по заданному фильтру|Получение списка актуальной информации о транзакциях по заданному фильтру|
|/api/v1/person/create-person|POST|Запрос на создание пользователя|Ответ с токеном доступа к системе|Создание пользователя с последующей его авторизацие в системе|
|/api/v1/person/login-person|POST|Запрос на авторизацию пользователя |Ответ с токеном доступа к системе|Авторизация пользователя в системе по его логину и паролю|
|/api/v1/person/update-person|PATCH|Запрос на обновление данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного обновления|Обновление данных пользователя|
|/api/v1/person/delete-person/{id}|DELETE|UUID пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного удаления|Удаление пользователя из системы|
|/api/v1/wallet/create|POST|Запрос на создание кошелька, токен доступа|Ответ c UUID созданного кошелька|Создание нового кошелька|
|/api/v1/wallet/info/{id}|GET|UUID кошелька, токен доступа|Ответ с актуальной информацией о кошельке|Получение актуальной информации о кошельке по его UUID|
|/api/v1/currency-rate/get-rate|GET|Код исходной валюты, код целевой валюты, идентификатор конкретного поставщика данных, дата курса валюты, токен доступа|Ответ с актуальной информацией о заданном курсе валют|Получение курса между двумя валютами на указанную дату/время|
|/api/v1/currency-rate/get-currencies|GET|Токен доступа|Ответ со списком поддерживаемых валют|Получение списка поддерживаемых валют|
|/api/v1/currency-rate/get-rate-providers|GET|Токен доступа|Ответ со списком провайдеров курсов валют|Получение списка провайдеров курсов валют|
|/api/v1/currency-rate/get-currency-info/{code}|GET|Трехбуквенный код валюты, токен доступа|Ответ с информацией о заданной валюте|Получение актуальной информации по заданному коду валюты|
|/api/v1/currency-rate/get-rate-provider-info/{code}|GET|Код поставщика валют, токен доступа|Ответ с информацией о заданной провайдере курсов валют|Получение актуальной информации по заданному коду провайдера валют|
|/api/v1/payment/get-payment-methods/{currencyCode}/{countryCode}|GET|Код валюты, код страны, токен доступа|Ответ со списком информации о спосабах доступных платежных методов |Получение списка доступных платежных методов по заданному коду валюты и коду страны|

### payment-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/payment/get-payment-methods/{currencyCode}/{countryCode}|GET|Код валюты, код страны, токен доступа|Ответ со списком информации о спосабах доступных платежных методов|Получение списка доступных платежных методов по заданному коду валюты и коду страны|
|/api/v1/payment/create-payment|POST|Запрос на создание платежа, токен доступа|Ответ с результатом создания платежа|Создание нового платежа|

### person-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/person/create-person|POST|Запрос на создание пользователя, токен доступа|Ответ с UUID созданного пользователя|Создание нового пользователя|
|/api/v1/person/delete-person/{personKeycloakId}|DELETE|UUID пользователя (Keycloak ID), токен доступа|Ответ со статусом 200 ОК в случае успешного удаления|Удаление пользователя по его UUID|
|/api/v1/person/undo-delete-person|POST|Запрос на отмену удаления пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешной отмены|Отмена ранее выполненного удаления пользователя|
|/api/v1/person/update-person|PATCH|Запрос на обновление данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного обновления|Обновление данных пользователя|
|/api/v1/person/undo-update-person|POST|Запрос на отмену обновления данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешной отмены|Отмена ранее выполненного обновления данных пользователя|
|/api/v1/person/get-person-info/{personKeycloakId}|GET|UUID пользователя (Keycloak ID), токен доступа|Ответ с актуальной информацией о пользователе|Получение актуальной информации о пользователе по его UUID|

### transaction-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/transaction/init|POST|Запрос на инициализацию транзакции, токен доступа|Ответ с информацией на запрос инициализации транзакции|Инициализация транзакции|
|/api/v1/transaction/confirm|POST|Запрос на подтверждение ранее инициализированной транзакции, токен доступа|Ответ c UUID подтвержденной транзакции|Подтверждение ранее инициализированной транзакции, начало ее обработки|
|/api/v1/transaction/{id}/status|GET|UUID подтвержденной транзакции, токен доступа|Ответ с актуальным статусом подтвержденной транзакции|Получение актуального статутса ранее подтвержденной транзакции по ее UUID|
|/api/v1/transactions|GET|UUID пользователя, UUID кошелька, тип платежа, статус транзакции, диапазон дат транзакции, начальная странца, число транзакций на странице, токен доступа |Ответ со списком информации о транзакциях по заданному фильтру|Получение списка актуальной информации о транзакциях по заданному фильтру|
|/api/v1/transaction/{id}/fail|POST|UUID транзакции, токен доступа|Ответ со статусом 200 ОК в случае успешного выполнения операции|Компенсация ранее подтвержденной транзакции по заданному UUID|

### wallet-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/wallet/create|POST|Запрос на создание кошелька, токен доступа|Ответ с UUID созданного кошелька|Создание нового кошелька|
|/api/v1/wallet/info/{id}|GET|UUID кошелька, токен доступа|Ответ с актуальной информацией о кошельке|Получение актуальной информации о кошельке по его UUID|
|/api/v1/wallet/currency/{id}|GET|UUID кошелька, токен доступа|Ответ с кодом валюты кошелька|Получение кода валюты кошелька по его UUID|
|/api/v1/wallet/deposit|POST|Запрос на пополнение кошелька, токен доступа|Ответ с UUID кошелька|Пополнение баланса кошелька на заданную сумму|
|/api/v1/wallet/withdrawal|POST|Запрос на списание средств с кошелька, токен доступа|Ответ с UUID кошелька|Списание заданной суммы с баланса кошелька|
|/api/v1/wallet/transfer|POST|Запрос на перевод средств между кошельками, токен доступа|Ответ с массивом UUID кошельков: исходного и целевого|Перевод средств с одного кошелька на другой|

### webhook-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|/api/v1/webhooks/payment-provider|POST|Хэш-код токена доступа, алгоритм хэширования, строка JSON представляющая запрос на операцию (выплата, пополнение)|Ответ со статусом 200 ОК в случае успешной обработки запроса|Прием запроса на обработку операции пополнения или выплаты|

### notification-service
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
||||||
___
## Конфигурация <a id="configuration"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

Раздел в процессе разработки
___
## Сборка <a id="build"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

```
############################################################################
# Запуск команд производить находясь в директории соответствующего сервиса #
############################################################################

###########################
# Сборка целевого сервиса #
###########################

# Для Windows
.\gradlew.bat clean genApi build

# Для Linux / macOS
./gradle clean genApi build

########################################################################
# Генерация исходников на основе OpenAPI спецификации целевого сервиса #
########################################################################

# Для Windows
.\gradlew.bat clean genApi

# Для Linux / macOS
./gradle clean genApi
```
___
## Тестирование <a id="test"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

### Ручное <a id="manualtest"></a>
___
#### Транзакции (инициализация / подтверждение / статус)
```
# See API details: individuals-api/openapi/individuals-api-service-api-specification.yaml
# Initialize deposit transaction

curl -X POST http://localhost:8081/api/v1/transaction/deposit/init \ 
-H "Content-Type: application/json" \
-d '{ "wallet_id": "REPLACE_ON_UUID", "amount": 1.00, "currency_code": "RUB" }'

# Confirm deposit transaction

curl -X POST http://localhost:8081/api/v1/transaction/deposit/confirm \
-H "Content-Type: application/json" \
-d '{ "user_id": "REPLACE_ON_UUID", "wallet_id": "REPLACE_ON_UUID", "operation_id": "REPLACE_ON_UUID", "payment_method_id": 1, "amount": 1.00, "currency_code": "RUB" }'

# Initialize withdrawal transaction

curl -X POST http://localhost:8081/api/v1/transaction/withdrawal/init \ 
-H "Content-Type: application/json" \
-d '{ "wallet_id": "REPLACE_ON_UUID", "amount": 1.00, "currency_code": "RUB" }'

# Confirm withdrawal transaction

curl -X POST http://localhost:8081/api/v1/transaction/withdrawal/confirm \
-H "Content-Type: application/json" \
-d '{ "user_id": "REPLACE_ON_UUID", "wallet_id": "REPLACE_ON_UUID", "operation_id": "REPLACE_ON_UUID", "payment_method_id": 1, "amount": 1.00, "currency_code": "RUB" }'

# Initialize transfer transaction

curl -X POST http://localhost:8081/api/v1/transaction/transfer/init \ 
-H "Content-Type: application/json" \
-d '{ "wallet_id": "REPLACE_ON_UUID", "target_wallet_id": "REPLACE_ON_UUID", "amount": 1.00, "currency_code": "RUB" }'

# Confirm transfer transaction

curl -X POST http://localhost:8081/api/v1/transaction/transfer/confirm \
-H "Content-Type: application/json" \
-d '{ "user_id": "REPLACE_ON_UUID", "wallet_id": "REPLACE_ON_UUID", "target_wallet_id": "REPLACE_ON_UUID", "operation_id": "REPLACE_ON_UUID", "payment_method_id": 1, "amount": 1.00, "currency_code": "RUB" }'

# Status of transaction

curl -X GET http://localhost:8081/api/v1/transaction/REPLACE_ON_UUID/status
```
___
#### Кошельки (создание / информация)
```
# See API details: individuals-api/openapi/individuals-api-service-api-specification.yaml
# Create wallet

curl -X POST http://localhost:8081/api/v1/wallet/create \
-H "Content-Type: application/json" \
-d '{ "user_id": "REPLACE_ON_UUID", "name": "My Personal Wallet", "balance": 100.00, "currency_code": "USD", "user_type": "PERSONAL", "creator": "test-user", "modifier": "test-user", "wallet_status": "ACTIVE" }'

# Get wallet info
curl -X GET http://localhost:8081/api/v1/wallet/info/REPLACE_ON_UUID
```
___
#### Пользователи (создание / информация / удаление / логин) 
```
# See API details: individuals-api/openapi/individuals-api-service-api-specification.yaml
# Create person

curl http://localhost:8081/api/v1/person/create-person \
-H "Content-Type: application/json" \
-d '{ "username": "person", "password": "123", "confirm_password": "123", "first_name": "Firstname", "last_name": "Lastname", "email": "person@post.aq", "phone_number": "12345678901", "passport_number": "1234567890", "active": true, "country": { "name": "Country", "code": "CTR" }, "address": { "state": "State", "city": "City", "address": "Address Street", "zipCode": "zip_code" } }'

# Get person info

curl -X GET http://localhost:8081/api/v1/person/get-person-info

# Delete person

curl -X DELETE http://localhost:8081/api/v1/person/delete-person/PERSON_KEYCLOAK_UUID

#Login person

curl -X POST http://localhost:8081/api/v1/person/login-person \
-H "Content-Type: application/json" \
-d '{ "email": "person@post.aq", "password": "123" }'

```
___
### Автоматическое <a id="autotest"></a>
```
############################################################################
# Запуск команд производить находясь в директории соответствующего сервиса #
############################################################################

# Для Windows
.\gradlew.bat clean genApi test

# Для Linux / macOS
./gradle clean genApi test
```
___
## Запуск <a id="start"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

```
####################################################################
# Запуск команд производить находясь в корневой директории проекта #
####################################################################

# Запуск
docker-compose up

# Отключение
docker-compose down
```
___
## Текущее состояние проекта <a id="current_state"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

|Сервис|Статус|
|------|----|
|individuals-api|сдан|
|person-service|сдан|
|transaction-service|сдан|
|wallet-service|сдан|
|currency-rate-service|сдан|
|fake-payment-provider-service|сдан|
|payment-service|сдан|
|webhook-service|сдан|
|notification-service|в разработке|
___
## Комментарии <a id="comments"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

* Валидные миграции схем данных находятся на ветке **master**;
* Ссылки раздела <a href="#architecture">архитектура</a> указывают на актуальную на момент разработки версию проекта на ветке master;
___
## Использование ИИ <a id="aiusing"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

Раздел в процессе разработки
___