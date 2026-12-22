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

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис представляет единственную точку входа в систему и не отвечает за хранение данных. Маршрутизирует запросы к сервисам:
* person-service (создание, обновление, удаление пользователей, получение информации о пользователе);
* transaction-service (инициализация и подтверждение транзакции, запрос статуса транзакции и списка по заданным критериям);
* wallet-service (создание кошелька, получение информации о кошельке);
* currency-rate-service (запрос курса валют, информация о провайдерах валют);
* payment-service (запрос доступных способов платежей, запрос на проведение платежа);
* keycloak (хранение учетных данных пользователей, управление токенами доступа / обновления);

Сервис сконфигурирован как клиент и сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена 
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/individuals-api/openapi/individuals-api-service-api-specification.yaml">контракте</a> OpenAPI. 
Сервис разработан в реактивной парадигме (Spring Boot Webflux). Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами.|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/token/refresh-token`|`POST`|Запрос на обновление токена, токен доступа|Ответ с обновленными токеном доступа и токеном обновления|Обновление токена достпа и токена обновления|
|`/api/v1/transaction/{type}/init`|`POST`|Запрос на инициализацию транзакции, токен доступа|Ответ с информацией на запрос инициализации транзакции|Инициализация транзакции|
|`/api/v1/transaction/{type}/confirm`|`POST`|Запрос на подтверждение ранее инициализированной транзакции, токен доступа|Ответ c UUID подтвержденной транзакции|Подтверждение ранее инициализированной транзакции, начало ее обработки|
|`/api/v1/transaction/{id}/status`|`GET`|UUID подтвержденной транзакции, токен доступа|Ответ с актуальным статусом подтвержденной транзакции|Получение актуального статутса ранее подтвержденной транзакции по ее UUID|
|`/api/v1/transactions`|`GET`|UUID пользователя, UUID кошелька, тип платежа, статус транзакции, диапазон дат транзакции, начальная странца, число транзакций на странице, токен доступа |Ответ со списком информации о транзакциях по заданному фильтру|Получение списка актуальной информации о транзакциях по заданному фильтру|
|`/api/v1/person/create-person`|`POST`|Запрос на создание пользователя|Ответ с токеном доступа к системе|Создание пользователя с последующей его авторизацие в системе|
|`/api/v1/person/login-person`|`POST`|Запрос на авторизацию пользователя |Ответ с токеном доступа к системе|Авторизация пользователя в системе по его логину и паролю|
|`/api/v1/person/update-person`|`PATCH`|Запрос на обновление данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного обновления|Обновление данных пользователя|
|`/api/v1/person/delete-person/{id}`|`DELETE`|UUID пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного удаления|Удаление пользователя из системы|
|`/api/v1/wallet/create`|`POST`|Запрос на создание кошелька, токен доступа|Ответ c UUID созданного кошелька|Создание нового кошелька|
|`/api/v1/wallet/info/{id}`|`GET`|UUID кошелька, токен доступа|Ответ с актуальной информацией о кошельке|Получение актуальной информации о кошельке по его UUID|
|`/api/v1/currency-rate/get-rate`|`GET`|Код исходной валюты, код целевой валюты, идентификатор конкретного поставщика данных, дата курса валюты, токен доступа|Ответ с актуальной информацией о заданном курсе валют|Получение курса между двумя валютами на указанную дату/время|
|`/api/v1/currency-rate/get-currencies`|`GET`|Токен доступа|Ответ со списком поддерживаемых валют|Получение списка поддерживаемых валют|
|`/api/v1/currency-rate/get-rate-providers`|`GET`|Токен доступа|Ответ со списком провайдеров курсов валют|Получение списка провайдеров курсов валют|
|`/api/v1/currency-rate/get-currency-info/{code}`|`GET`|Трехбуквенный код валюты, токен доступа|Ответ с информацией о заданной валюте|Получение актуальной информации по заданному коду валюты|
|`/api/v1/currency-rate/get-rate-provider-info/{code}`|`GET`|Код поставщика валют, токен доступа|Ответ с информацией о заданной провайдере курсов валют|Получение актуальной информации по заданному коду провайдера валют|
|`/api/v1/payment/get-payment-methods/{currencyCode}/{countryCode}`|`GET`|Код валюты, код страны, токен доступа|Ответ со списком информации о спосабах доступных платежных методов |Получение списка доступных платежных методов по заданному коду валюты и коду страны|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|TokenRequestDto|`refresh_token`|отсутствуют|Запрос JWT обновления пользователя|
|TokenResponseDto|`person_keycloak_id`, `access_token`, `refresh_token`, `expires_in`, `token_type`|отсутствуют|Ответ с парой JWT (доступа + обновления) |
|InitTransactionRequestDto|`wallet_id`, `amount`, `currency_code`|`target_wallet_id`, `wallet_conversion_rate`, `target_wallet_conversion_rate`, `payment_type`|Запрос на инициализацию транзакции |
|InitTransactionResponseDto|`wallet_id`, `available`, `payment_type`|`operation_id`, `amount`, `conversion_rate`, `fee`, `total_amount`, `description`, `currency_code`|Ответ на запрос на инициализацию транзакции|
|ConfirmTransactionRequestDto|`user_id`, `wallet_id`, `payment_method_id`, `amount`, `currency_code`|`target_wallet_id`, `operation_id`, `wallet_conversion_rate`, `target_wallet_conversion_rate`, `payment_type|Запрос на подтверждение транзакции|
|TransactionInfoResponseDto|`transaction_id`, `user_id`, `wallet_id`, `wallet_amount`, `payment_type`, `currency_code`|`target_wallet_id`, `target_wallet_amount`|Данные с информацией о транзакции|
|CreatePersonRequestDto|`username`, `password`, `confirm_password`, `first_name`, `last_name`, `email`, `phone_number`, `passport_number`, `country`, `address`|`person_keycloak_id`, `active`|Запрос на создание пользователя|
|UpdatePersonRequestDto|`person_keycloak_id`|`first_name`, `last_name`, `phone_number`, `passport_number`, `active`, `country`, `address`|Запрос на обновление пользователя|
|PersonInfoResponseDto|`first_name`, `last_name`, `email`, `phone_number`, `passport_number`, `country`, `address`|отсутствуют|Данные с информацией о пользователе|
|LoginPersonRequestDto|`email`, `password`|отсутствуют|Запрос на логин пользователя|
|CreateWalletRequestDto|`user_id`, `name`, `currency_code`, `user_type`, `creator`, `modifier`, `wallet_status`|`balance`|Запрос на создание кошелька|
|WalletInfoResponseDto|`wallet_id`, `user_id`, `name`, `balance`, `currency_code`, `user_type`, `creator`, `modifier`, `wallet_status`, `created_at`, `modified_at`|отсутствуют|Ответ с информацией о кошельке |
|RateResponseDto|отсутствуют|`sourceCode`, `destinationCode`, `rate`, `rateDate`, `providerCode`|Ответ с информацией об обменном курсе валютной пары|
|CurrencyResponseDto|отсутствуют|`code`, `isoCode`, `description`, `active`, `symbol`|Ответ с информацией о валюте|
|RateProviderResponseDto|отсутствуют|`providerCode`, `providerName`, `description`, `date`, `active`|Ответ с информацией о поставщике валют|
|PaymentMethodResponseDto|`payment_method_id`, `payment_method`|`image_url`, `description`, `placeholder`, `data_type`, `validation_type`, `validation_rule`, `default_value`, `values_options`|Ответ с информацией о доступных платежных методах|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`400`|`ILLEGAL_ARGUMENT`|Запрос содержит невалидный аргумент|
|`400`|`UNEXPECTED_ARGUMENT`|Обнаружен недопустимый аргумент|
|`500`|`IO_ERROR`|Ошибка чтения потока ввода/вывода|
|`400`|`OPERATION_NOT_ALLOWED`|Попытка вызова недопустимой операции|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`4xx`|`EXTERNAL_SERVICE_CALL_CLIENT_ERROR`|Запрос к внешнему сервису завершился ошибкой клиента|
|`5xx`|`EXTERNAL_SERVICE_CALL_SERVER_ERROR`|Запрос к внешнему сервису завершился ошибкой сервера|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`individuals-api/build/generated/openapi/individuals-api-service/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApiControllers` скрипта сборки: `individuals-api/build.gradle.kts` |
|Интерфесы клиентов|`individuals-api/build/generated/openapi/**_service/src/main/java/aq/project/**_service`|Генерация осуществляется по инструкции задачи: `genApiContractTask` скрипта сборки: `individuals-api/build.gradle.kts`|
|Схемы данных (DTO)|`individuals-api/build/generated/openapi/individuals-api-service/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `individuals-api/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`OAUTH2_JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`OAUTH2_JWT_JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`OAUTH2_CLIENT_PROVIDER_KEYCLOAK_TOKEN_URI`|Настройка клиента OAuth2.0. Адрес по которому клиент получает токен доступа|
|`OAUTH2_CLIENT_PROVIDER_KEYCLOAK_ISSUER_URI`|Настройка клиента OAuth2.0. Адрес для получения публичных ключей, а также проверки издателя iss|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_CLIENT_ID`|Идентификатор клиента (сервиса). В терминах "логин/пароль" - это "логин" |
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_CLIENT_SECRET`|Секрет клиента (сервиса). В терминах "логин/пароль" - это "пароль"|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_ADMIN_ID`|Логин администратора realm платежной системы|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_ADMIN_SECRET`|Пароль администратора realm платежной системы||
|`KEYCLOAK_SERVICE_NAME`|Название сервиса Keycloak|
|`KEYCLOAK_REALM`|Название области платежной системы|
|`KEYCLOAK_SERVICE_URI`|URI сервиса Keycloak|
|`KEYCLOAK_ADMIN_URI`|URI адмимнистрирования учетных данных пользователя Keycloak|
|`PERSON_SERVICE_NAME`|Название сервиса person-service|
|`PERSON_SERVICE_URI`|URI сервиса person-service|
|`WALLET_SERVICE_NAME`|Название сервиса wallet-service|
|`WALLET_SERVICE_URI`|URI сервиса wallet-service|
|`TRANSACTION_SERVICE_NAME`|Название сервиса transaction-service|
|`TRANSACTION_SERVICE_URI`|URI сервиса transaction-service|
|`CURRENCY_RATE_SERVICE_NAME`|Название сервиса currency-rate-service|
|`CURRENCY_RATE_SERVICE_URI`|URI сервиса currency-rate-service|
|`PAYMENT_SERVICE_NAME`|Название сервиса payment-service|
|`PAYMENT_SERVICE_URI`|URI сервиса payment-service|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`individuals-api.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`individuals-api.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### person-service <a id="person_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис отвечает за хранение, учет и доступ к данным пользователя, а также аудит и компенсацию операций. 
Постоянство данных осуществляется реляционной базой данных PostgreSQL в связке с технологией объектно-реляционного 
отображения Hibernate.

Сервис сконфигурирован как сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/person-service/openapi/person-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к слою репозитория для связи с базой даннхы.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища, ведет аудит операций.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/person/create-person`|`POST`|Запрос на создание пользователя, токен доступа|Ответ с UUID созданного пользователя|Создание нового пользователя|
|`/api/v1/person/delete-person/{personKeycloakId}`|`DELETE`|UUID пользователя (Keycloak ID), токен доступа|Ответ со статусом 200 ОК в случае успешного удаления|Удаление пользователя по его UUID|
|`/api/v1/person/undo-delete-person`|`POST`|Запрос на отмену удаления пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешной отмены|Отмена ранее выполненного удаления пользователя|
|`/api/v1/person/update-person`|`PATCH`|Запрос на обновление данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешного обновления|Обновление данных пользователя|
|`/api/v1/person/undo-update-person`|`POST`|Запрос на отмену обновления данных пользователя, токен доступа|Ответ со статусом 200 ОК в случае успешной отмены|Отмена ранее выполненного обновления данных пользователя|
|`/api/v1/person/get-person-info/{personKeycloakId}`|`GET`|UUID пользователя (Keycloak ID), токен доступа|Ответ с актуальной информацией о пользователе|Получение актуальной информации о пользователе по его UUID|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|CreatePersonRequestDto|`username`, `password`, `confirm_password`, `first_name`, `last_name`, `email`, `phone_number`, `passport_number`, `country`, `address`|`person_keycloak_id`, `active`|Запрос на создание пользователя|
|UpdatePersonRequestDto|`person_keycloak_id`|`first_name`, `last_name`, `phone_number`, `passport_number`, `active`, `country`, `address`|Запрос на обновление пользователя|
|PersonInfoResponseDto|`first_name`, `last_name`, `email`, `phone_number`, `passport_number`, `country`, `address`|отсутствуют|Данные с информацией о пользователе|
|AddressDto|отсутствуют|`state`, `city`, `address`, `zip_code`|Данные с информацией об адресе|
|CountryDto|отсутствуют|'name', `code`|Дааные с информацией о стране|
|UndoUpdatePersonRequestDto|`person_keycloak_id`|`description`|Запрос на отмену обновления пользователя|
|UndoDeletePersonRequestDto|`person_keycloak_id`|`description`|Запрос на отмену удаления пользователя|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`409`|`ENTITY_ALREADY_EXISTS`|Сущность уже существует|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`400`|`ILLEGAL_OPERATION_STATE`|Неверное состояние операции|
|`400`|`MALFORMED_REQUEST_BODY`|Запрос содержит неправильно сформированное тело|
|`500`|`ILLEGAL_ARGUMENT`|Непрвильный аргумент|
|`500`|`UNEXPECTED_ERROR`|Непредвиденная ошибка времени выполнения|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`person-service/build/generated/openapi/api-contract/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `person-service/build.gradle.kts` |
|Схемы данных (DTO)|`person-service/build/generated/openapi/api-contract/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `person-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`JWT_JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`DB_USERNAME`|Пользователь базы данных|
|`DB_PASSWORD`|Пароль пользователя базы данных|
|`DB_HOST`|URI базы данных|
|`DB_PORT`|Порт базы данных|
|`DB_NAME`|Название базы данных|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`person-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`person-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### currency-rate-service <a id="currency_rate_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис осуществляет доступ к актуальному курсу валют, информацию о валютах и их поставщиках. 
Для получения информации о валютах сервис связывается с внешним поставщиком валют при помощи REST API. 
В работе сервиса используется планировщик, который после запуска с равными промежутками времени запрашивает 
все необходимые данные у поставщика валют, переводит их в сущности сервиса и сохраняет в реляционной базе данных 
PostgreSQL с использованием объектно-реляционномого отображения Hibernate. 

Сервис сконфигурирован сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/currency-rate-service/openapi/currency-rate-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/currency-rate/get-rate`|`GET`|Код исходной валюты, код целевой валюты, идентификатор поставщика курсов валют, дата курса валюты, токен доступа|Ответ с информацией о курсе между двумя валютами|Получение курса между исходной и целевой валютами на указанную дату/время. Если поставщик не указан, возвращается средний курс по всем доступным поставщикам|
|`/api/v1/currency-rate/get-currencies`|`GET`|Токен доступа|Ответ со списком поддерживаемых валют|Получение списка поддерживаемых валют|
|`/api/v1/currency-rate/get-rate-providers`|`GET`|Токен доступа|Ответ со списком поставщиков курсов валют|Получение списка поставщиков курсов валют|
|`/api/v1/currency-rate/get-currency-info/{code}`|`GET`|Трехбуквенный код валюты, токен доступа|Ответ с информацией о заданной валюте|Получение актуальной информации по заданному коду валюты|
|`/api/v1/currency-rate/get-rate-provider-info/{code}`|`GET`|Код поставщика курсов валют, токен доступа|Ответ с информацией о заданном поставщике курсов валют|Получение актуальной информации по заданному коду поставщика курсов валют|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|RateResponseDto|отсутствуют|`sourceCode`, `destinationCode`, `rate`, `rateDate`, `providerCode`|Ответ с информацией об обменном курсе валютной пары|
|CurrencyResponseDto|отсутствуют|`code`, `isoCode`, `description`, `active`, `symbol`|Ответ с информацией о валюте|
|RateProviderResponseDto|отсутствуют|`providerCode`, `providerName`, `description`, `date`, `active`|Ответ с информацией о поставщике валют|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`400`|`ILLEGAL_ARGUMENT`|Непрвильный аргумент|
|`400`|`MALFORMED_PROVIDER_RESPONSE`|Ошибка в процессе парсинга данных провайдера валют|
|`500`|`UNEXPECTED_ERROR`|Непредвиденная ошибка времени выполнения|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`currency-rate-service/build/generated/openapi/api-contract/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `currency-rate-service/build.gradle.kts` |
|Схемы данных (DTO)|`currency-rate-service/build/generated/openapi/api-contract/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `currency-rate-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`JWT_JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`DB_USERNAME`|Пользователь базы данных|
|`DB_PASSWORD`|Пароль пользователя базы данных|
|`DB_HOST`|URI базы данных|
|`DB_PORT`|Порт базы данных|
|`DB_NAME`|Название базы данных|
|`DEFAULT_RATE_PROVIDER_CODE`|Код провайдера валют по умолчанию|
|`DEFAULT_RATE_PROVIDER_NAME`|Название провайдера валют по умолчанию|
|`DEFAULT_RATE_PROVIDER_ADJUSTMENT_FACTOR`|Поправочный коэффициент провайдера валют по умолчанию|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`currency-rate-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`currency-rate-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### transaction-service <a id="transaction_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис осуществляет управление транзакциями: ведет их учет, инициализацию и подтверждение, а также предоставляет 
доступ к их информации. Маршрутизирует запросы к сервису кошельков. Хранение данных сервиса осуществляется при помощи 
реляционной базы данных PostgreSQL и технологии объектно-реляционного отображения Hibernate.

Сервис сконфигурирован как клиент и сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/transaction-service/openapi/transaction-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных.|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Слушатель Kafka|Принимает входящие события от подписанных топиков.|
|Планировщик|Асинхронно выполняет запланированное по расписанию задание.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/transaction/init`|`POST`|Запрос на инициализацию транзакции, токен доступа|Ответ с информацией на запрос инициализации транзакции|Инициализация транзакции|
|`/api/v1/transaction/confirm`|`POST`|Запрос на подтверждение ранее инициализированной транзакции, токен доступа|Ответ c UUID подтвержденной транзакции|Подтверждение ранее инициализированной транзакции, начало ее обработки|
|`/api/v1/transaction/{id}/status`|`GET`|UUID подтвержденной транзакции, токен доступа|Ответ с актуальным статусом подтвержденной транзакции|Получение актуального статутса ранее подтвержденной транзакции по ее UUID|
|`/api/v1/transactions`|`GET`|UUID пользователя, UUID кошелька, тип платежа, статус транзакции, диапазон дат транзакции, начальная странца, число транзакций на странице, токен доступа |Ответ со списком информации о транзакциях по заданному фильтру|Получение списка актуальной информации о транзакциях по заданному фильтру|
|`/api/v1/transaction/{id}/fail`|`POST`|UUID транзакции, токен доступа|Ответ со статусом 200 ОК в случае успешного выполнения операции|Компенсация ранее подтвержденной транзакции по заданному UUID|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|InitTransactionRequestDto|`wallet_id`, `amount`, `wallet_conversion_rate`, `payment_type`, `currency_code`|`target_wallet_id`, `target_wallet_conversion_rate`|Запрос на инициализацию транзакции |
|InitTransactionResponseDto|`wallet_id`, `available`, `payment_type`|`operation_id`, `amount`, `conversion_rate`, `fee`, `total_amount`, `description`, `currency_code`|Ответ на запрос на инициализацию транзакции|
|ConfirmTransactionRequestDto|`user_id`, `wallet_id`, `amount`, `wallet_conversion_rate`, `payment_type`, `currency_code`|`target_wallet_id`, `operation_id`, `wallet_conversion_rate`, `target_wallet_conversion_rate`, `payment_type|Запрос на подтверждение транзакции|
|TransactionInfoResponseDto|`transaction_id`, `user_id`, `wallet_id`, `wallet_amount`, `payment_type`, `currency_code`|`target_wallet_id`, `target_wallet_amount`|Данные с информацией о транзакции|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`400`|`INVALID_TRANSACTION_STATUS`|Неверный статус транзакции|
|`400`|`ILLEGAL_FEE_VALUE`|Неправильное значение комиссии|
|`500`|`INSUFFICIENT_AMOUNT`|Недостаточно средств|
|`500`|`UNEXPECTED_PAYMENT_TYPE`|Неверный тип платежа|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`4xx`|`EXTERNAL_SERVICE_CALL_CLIENT_ERROR`|Запрос к внешнему сервису завершился ошибкой клиента|
|`5xx`|`EXTERNAL_SERVICE_CALL_SERVER_ERROR`|Запрос к внешнему сервису завершился ошибкой сервера|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`transaction-service/build/generated/openapi/transaction-service/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApiControllers` скрипта сборки: `transaction-service/build.gradle.kts` |
|Интерфесы клиентов|`transaction-service/build/generated/openapi/**_service/src/main/java/aq/project/**_service`|Генерация осуществляется по инструкции задачи: `genApiContractTask` скрипта сборки: `transaction-service/build.gradle.kts`|
|Схемы данных (DTO)|`transaction-service/build/generated/openapi/transaction-service/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `transaction-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`KAFKA_BOOTSTRAP_SERVERS`|Адреса к Kafka-узлам|
|`OAUTH2_CLIENT_PROVIDER_KEYCLOAK_ISSUER_URI`|Настройка клиента OAuth2.0. Адрес для получения публичных ключей, а также проверки издателя iss|
|`OAUTH2_CLIENT_PROVIDER_KEYCLOAK_TOKEN_URI`|Настройка клиента OAuth2.0. Адрес по которому клиент получает токен доступа|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_CLIENT_ID`|Идентификатор клиента (сервиса). В терминах "логин/пароль" - это "логин"|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_CLIENT_SECRET`|Секрет клиента (сервиса). В терминах "логин/пароль" - это "пароль"|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_ADMIN_ID`|Логин администратора realm платежной системы|
|`OAUTH2_CLIENT_REGISTRATION_KEYCLOAK_ADMIN_SECRET`|Пароль администратора realm платежной системы|
|`JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`KEYCLOAK_SERVICE_BASE_URI`|URI сервиса Keycloak|
|`WALLET_SERVICE_BASE_URI`|URI сервиса wallet-service|
|`SHARD0_DB_URL`|URI базы данных|
|`SHARD0_DB_USERNAME`|Имя пользователя базы данных|
|`SHARD0_DB_PASSWORD`|Пароль пользователя базы данных|
|`SHARD1_DB_URL`|URI базы данных|
|`SHARD1_DB_USERNAME`|Имя пользователя базы данных|
|`SHARD1_DB_PASSWORD`|Пароль пользователя базы данных|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`transaction-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`transaction-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### wallet-service <a id="wallet_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис осуществляет управление кошельками: ведет их учет, предоставляет операцию создания кошелька, позволяет пополнять, 
снимать и переводить средства, а также предоставляет доступ к их информации. Маршрутизирует запросы к сервису кошельков. 
Хранение данных сервиса осуществляется при помощи реляционной базы данных PostgreSQL и технологии объектно-реляционного 
отображения Hibernate.

Сервис сконфигурирован как сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/wallet-service/openapi/wallet-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Планировщик|Асинхронно выполняет запланированное по расписанию задание.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/wallet/create`|`POST`|Запрос на создание кошелька, токен доступа|Ответ с UUID созданного кошелька|Создание нового кошелька|
|`/api/v1/wallet/info/{id}`|`GET`|UUID кошелька, токен доступа|Ответ с актуальной информацией о кошельке|Получение актуальной информации о кошельке по его UUID|
|`/api/v1/wallet/currency/{id}`|`GET`|UUID кошелька, токен доступа|Ответ с кодом валюты кошелька|Получение кода валюты кошелька по его UUID|
|`/api/v1/wallet/deposit`|`POST`|Запрос на пополнение кошелька, токен доступа|Ответ с UUID кошелька|Пополнение баланса кошелька на заданную сумму|
|`/api/v1/wallet/withdrawal`|`POST`|Запрос на списание средств с кошелька, токен доступа|Ответ с UUID кошелька|Списание заданной суммы с баланса кошелька|
|`/api/v1/wallet/transfer`|`POST`|Запрос на перевод средств между кошельками, токен доступа|Ответ с массивом UUID кошельков: исходного и целевого|Перевод средств с одного кошелька на другой|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|CreateWalletRequestDto|`user_id`, `name`, `currency_code`, `user_type`, `creator`, `modifier`, `wallet_status`|`balance`|Запрос на создание кошелька|
|WalletInfoResponseDto|`wallet_id`, `user_id`, `name`, `balance`, `currency_code`, `user_type`, `creator`, `modifier`, `wallet_status`, `created_at`, `modified_at`|отсутствуют|Ответ с информацией о кошельке |
|DepositWalletRequestDto|`wallet_id`, `operation_id`, `amount`, `currency_code`|отсутствуют|Запрос на пополнение средств кошелька|
|WithdrawalWalletRequestDto|`wallet_id`, `operation_id`, `amount`, `currency_code`|отсутствуют|Запрос на снятие средств кошелька|
|TransferWalletRequestDto|`source_wallet_id`, `target_wallet_id`, `operation_id`, `transfer_amount`, `total_amount`, `currency_code`|отсутствуют|Запрос на перевод средств кошелька|
|ReserveReservationRequestDto|`wallet_id`, `operation_id`, `amount`, `currency_code`|отсутствуют|Запрос на резервирование средств кошелька|
|ReleaseReservationRequestDto|`wallet_id`, `operation_id`|отсутствуют|Запрос на освобождение зарезервированных средств кошелька|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`400`|`WALLET_IS_BLOCKED`|Кошелек заблокирован|
|`400`|`INSUFFICIENT_AMOUNT`|Недостаточно средств|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`400`|`RESERVATION_EXPIRED`|Срок резервирования средств истек|
|`400`|`RESERVED_AMOUNT_EXCEEDED`|Превышена сумма зарезервированных средств|
|`409`|`RESERVATION_STATUS_CONFLICT`|Конфликт статусов резервов|
|`409`|`INVALID_CURRENCY_CODE`|Неверный код валюты|
|`400`|`WALLET_BALANCE_EXCEEDED`|Превышен баланс кошелька|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`wallet-service/build/generated/openapi/api-contract/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `wallet-service/build.gradle.kts` |
|Схемы данных (DTO)|`wallet-service/build/generated/openapi/api-contract/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `wallet-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`SHARD0_DB_URL`|URI базы данных|
|`SHARD0_DB_USERNAME`|Имя пользователя базы данных|
|`SHARD0_DB_PASSWORD`|Пароль пользователя базы данных|
|`SHARD1_DB_URL`|URI базы данных|
|`SHARD1_DB_USERNAME`|Имя пользователя базы данных|
|`SHARD1_DB_PASSWORD`|Пароль пользователя базы данных|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`wallet-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`wallet-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### payment-service <a id="payment_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис осуществляет управление платежами: ведет их учет и предоставляет операцию создания платежей. 
Маршрутизирует запросы к сервису-эмулятору платежей. Хранение данных сервиса осуществляется при помощи реляционной 
базы данных PostgreSQL и технологии объектно-реляционного отображения Hibernate.

Сервис сконфигурирован как клиент и сервер ресурсов в потоке OAuth2.0 и требует обязательного наличия Bearer токена
JWT для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/payment-service/openapi/payment-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных.|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Слушатель Kafka|Принимает входящие события от подписанных топиков.|
|Планировщик|Асинхронно выполняет запланированное по расписанию задание.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/payment/get-payment-methods/{currencyCode}/{countryCode}`|`GET`|Код валюты, код страны, токен доступа|Ответ со списком информации о спосабах доступных платежных методов|Получение списка доступных платежных методов по заданному коду валюты и коду страны|
|`/api/v1/payment/create-payment`|`POST`|Запрос на создание платежа, токен доступа|Ответ с результатом создания платежа|Создание нового платежа|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|PaymentMethodResponseDto|`payment_method_id`, `payment_method`|`image_url`, `description`, `placeholder`, `data_type`, `validation_type`, `validation_rule`, `default_value`, `values_options`|Ответ с информацией о доступных платежных методах|
|CreatePaymentRequestDto|`transaction_id`, `payment_method_id`, `transaction_type`, `amount`, `currency_code`|отсутствуют|Запрос на создание платежа|
|CreatePaymentResponseDto|`transaction_id`, `payment_id`, `payment_status`|отсутствуют|Ответ на запрос на создание платежа|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`400`|`OPERATION_NOT_ALLOWED`|Операция запрещена|
|`500`|`UNEXPECTED_NULL_VALUE`|Получено null-значение|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`4xx`|`EXTERNAL_SERVICE_CALL_CLIENT_ERROR`|Запрос к внешнему сервису завершился ошибкой клиента|
|`5xx`|`EXTERNAL_SERVICE_CALL_SERVER_ERROR`|Запрос к внешнему сервису завершился ошибкой сервера|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`payment-service/build/generated/openapi/payment-service/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApiControllers` скрипта сборки: `payment-service/build.gradle.kts` |
|Интерфесы клиентов|`payment-service/build/generated/openapi/**_service/src/main/java/aq/project/**_service`|Генерация осуществляется по инструкции задачи: `genApiContractTask` скрипта сборки: `payment-service/build.gradle.kts`|
|Схемы данных (DTO)|`payment-service/build/generated/openapi/payment-service/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `payment-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`KAFKA_BOOTSTRAP_SERVERS`|Адреса к Kafka-узлам|
|`JWT_ISSUER_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес сервера авторизации, который выдает токены|
|`JWT_JWK_SET_URI`|Настройка сервиса ресурсов OAuth2.0. Адрес для получения публичных ключей|
|`DB_USERNAME`|Пользователь базы данных|
|`DB_PASSWORD`|Пароль пользователя базы данных|
|`DB_HOST`|URI базы данных|
|`DB_PORT`|Порт базы данных|
|`DB_NAME`|Название базы данных|
|`FAKE_PAYMENT_PROVIDER_SERVICE_BASE_URI`|URI сервиса fake-payment-provider|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`payment-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`payment-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### fake-payment-provider-service <a id="fake_payment_provider_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис представляет собой эмулятор внешней платежной системы. Обрабатывает запросы на пополнение и вывод средств, 
маршрутизирует запросы к сервису вебхуков. Хранение данных сервиса осуществляется при помощи реляционной базы данных 
PostgreSQL и технологии объектно-реляционного отображения Hibernate. 

Сервис защищен базовой аутентификацией и требует обязательного наличия заголовка Authorization Basic 
с валидными учетными данными пользователя сервиса для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/fake-payment-provider-service/openapi/fake-payment-provider-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных.|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Планировщик|Асинхронно выполняет запланированное по расписанию задание.|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/transactions/create`|`POST`|Запрос на создание транзакции, данные базовой авторизации мерчанта|Ответ с информацией о созданной транзакции|Создание новой транзакции|
|`/api/v1/transactions/list-on-period`|`GET`|Дата начала периода, дата окончания периода, данные базовой авторизации мерчанта|Ответ со списком информации о транзакциях за заданный период|Получение списка транзакций за заданный период|
|`/api/v1/transactions/info/{id}`|`GET`|UUID транзакции, данные базовой авторизации мерчанта|Ответ с информацией о заданной транзакции|Получение информации о транзакции по ее UUID|
|`/api/v1/payouts/create`|`POST`|Запрос на создание выплаты, данные базовой авторизации мерчанта|Ответ с информацией о созданной выплате|Создание новой выплаты|
|`/api/v1/payouts/list-on-period`|`GET`|Диапазон дат создания выплат (необязательно), данные базовой авторизации мерчанта|Ответ со списком информации о выплатах за заданный период|Получение списка выплат, опционально отфильтрованных по дате создания|
|`/api/v1/payouts/info/{id}`|`GET`|UUID выплаты, данные базовой авторизации мерчанта|Ответ с информацией о заданной выплате|Получение информации о выплате по ее UUID|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|CreateTransactionRequestDto|`merchant_id`, `amount`, `currency_code`, `payment_method`|`external_id`, `payment_id`, `notification_url`, `description`|Запрос на создание пополнения|
|TransactionInfoResponseDto|`id`, `merchant_id`, `amount`, `currency_code`, `payment_method`, `status`, `created_at`|`updated_at`, `description`, `external_id`, `notification_url`|Ответ с информацией о пополнении|
|CreatePayoutRequestDto|`merchant_id`, `amount`, `currency_code`|`external_id`, `payment_id`, `notification_url`|Запрос на создание выплаты|
|PayoutInfoResponseDto|`id`, `merchant_id`, `amount`, `currency_code`, `status`, `created_at`|`updated_at`, `external_id`, `notification_url`|Ответ с информацией о выплате|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`404`|`ENTITY_NOT_FOUND`|Сущность не найдена |
|`409`|`ENTITY_ALREADY_EXISTS`|Сущность уже существует|
|`403`|`FORBIDDEN_MERCHANT_ID`|Мерчанту с указанным ID отказано в доступе|
|`400`|`OPERATION_NOT_ALLOWED`|Недопустимая операция|
|`500`|`UNEXPECTED_NULL_VALUE`|Недопустимое null-значение|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|
|`4xx`|`EXTERNAL_SERVICE_CALL_CLIENT_ERROR`|Запрос к внешнему сервису завершился ошибкой клиента|
|`5xx`|`EXTERNAL_SERVICE_CALL_SERVER_ERROR`|Запрос к внешнему сервису завершился ошибкой сервера|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`fake-payment-provider-service/build/generated/openapi/fake-payment-provider-service/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApiControllers` скрипта сборки: `fake-payment-provider-service/build.gradle.kts` |
|Интерфесы клиентов|`fake-payment-provider-service/build/generated/openapi/**_service/src/main/java/aq/project/**_service`|Генерация осуществляется по инструкции задачи: `genApiContractTask` скрипта сборки: `fake-payment-provider-service/build.gradle.kts`|
|Схемы данных (DTO)|`fake-payment-provider-service/build/generated/openapi/fake-payment-provider-service/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `fake-payment-provider-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`DB_USERNAME`|Пользователь базы данных|
|`DB_PASSWORD`|Пароль пользователя базы данных|
|`DB_HOST`|URI базы данных|
|`DB_PORT`|Порт базы данных|
|`DB_NAME`|Название базы данных|
|`WEBHOOK_SERVICE_BASE_URI`|URI сервиса webhook-service|
|`LOCAL_REPO_NAME`|Название nexus-репозитория|
|`LOCAL_REPO_USERNAME`|Логин nexus-репозитория|
|`LOCAL_REPO_PASSWORD`|Пароль nexus-репозитория|
|`LOCAL_REPO_URL`|URI nexus-репозитория|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`fake-payment-provider-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`fake-payment-provider-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### webhook-service <a id="webhook_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса
Сервис представляет собой эмулятор внешней платежной системы. Обрабатывает запросы на пополнение и вывод средств,
публикует результаты обработки входящих вебхуков в Kafka-топик. Хранение данных сервиса осуществляется при помощи 
реляционной базы данных PostgreSQL и технологии объектно-реляционного отображения Hibernate.

Сервис защищен http-фильтром, который требует обязательного наличия заголовков: x-access-token-hash и x-access-token-hash-alg
с валидными значениями хэш-кода токена доступа и алгоритмом хэширования для доступа к API.

Архитектура сервиса основана на <a href="https://github.com/U-235-92/payment-system/blob/master/webhook-service/openapi/webhook-service-api-specification.yaml">контракте</a> OpenAPI.
Более детальная информация представлена в нижележащих разделах.

#### Устройство сервиса
|Слой|Описание|
|----|--------|
|Контроллер|Реализуется на основе сгенерированного по спецификации интерфейса. Логики не содержит. Маршрутизирует запросы в слой сервиса.|
|Сервис|Содержит логику обработки запросов. Обращается к клиентскому слою для связи с внешними системами и сервису репозитория для связи с базой данных.|
|Клиент|Осуществляет вызовы внешних систем, переводит ошибки внешних сервисов во внутренние ошибки.|
|Репозиторий|Осуществляет постоянство, обновление и извлечение данных из реляционного хранилища.|
|Аспект|Перехватывает запросы к сервисам, отвечает за учет метрик, ведение журналирования, перехват ошибок, наблюдаемость.|
|Планировщик|Асинхронно выполняет запланированное по расписанию задание.|
|Производитель Kafka|Публикует события в Kafka-топик|
|Перехватчик ошибок|Переводит исключения сервиса в ответы RFC 9457 (ProblemDetail).|

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
|`/api/v1/webhooks/payment-provider`|`POST`|Хэш-код токена доступа, алгоритм хэширования, строка JSON представляющая запрос на операцию (выплата, пополнение)|Ответ со статусом 200 ОК в случае успешной обработки запроса|Прием запроса на обработку операции пополнения или выплаты|

#### Схема данных сервиса
|Наименование|Обязательные поля|Необязательные поля|Описание|
|------------|-----------------|-------------------|--------|
|UpdateStatusOperationRequestDto|`id`, `transaction_id`, `payment_id`, `status`, `operation_type`|`provider`, `description`, `notification_url`|Запрос на обновление статуса операции|
|ProblemDetail|отсутствуют|`type`, `title`, `status`, `detail`, `instance`, `code`, `trace_id`|Ответ с информацией о возникшей ошибке|

#### Коды ошибок сервиса
|Статус|Код|Описание|
|------|---|--------|
|`400`|`VALIDATION_FAILED`|Ошибка валидации DTO|
|`400`|`UNKNOWN_OPERATION_TYPE`|Неизвестный тип операции|
|`400`|`UNKNOWN_OPERATION_STATUS`|Неизвестный статус операции|
|`400`|`UNKNOWN_REQUEST_BODY`|Неизвестное тело запроса|
|`409`|`NOT_IDEMPOTENT_REQUEST`|Неуникальный запрос|
|`500`|`SERVICE_CALL_LIMIT_EXCEEDED`|Привышено допустимое число попыток запроса к сервису|

#### Генерация сервиса
|Генерируемая сущность|Конечная точка генерации|Описание|
|---------------------|------------------------|--------|
|Интерфейсы котроллеров|`webhook-service/build/generated/openapi/api-contract/src/main/java/aq/project/controller`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `webhook-service/build.gradle.kts` |
|Схемы данных (DTO)|`webhook-service/build/generated/openapi/api-contract/src/main/java/aq/project/dto`|Генерация осуществляется по инструкции задачи: `genApi` скрипта сборки: `webhook-service/build.gradle.kts`|

#### Конфигурация сервиса
|Переменная среды|Описание|
|----------------|--------|
|`OTEL_COLLECTOR_URI`|Адрес сервиса-сборщика телеметрии|
|`KAFKA_BOOTSTRAP_SERVERS`|Адреса к Kafka-узлам|
|`DB_USERNAME`|Пользователь базы данных|
|`DB_PASSWORD`|Пароль пользователя базы данных|
|`DB_HOST`|URI базы данных|
|`DB_PORT`|Порт базы данных|
|`DB_NAME`|Название базы данных|
|`ACCESS_TOKEN_KEY`|Секретный ключ токена доступа|
|`ACCESS_TOKEN_HASH_ALG`|Алгоритм хэширования секретного ключа|

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`webhook-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`webhook-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

### notification-service <a id="notification_service"></a>

<div style="text-align: right"><a href="#table_of_content">Оглавление</a></div>

#### Описание сервиса

#### Устройство сервиса

#### API сервиса
|Конечная точка|Метод|Входные данные|Выходные данные|Описание|
|--------------|-----|--------------|---------------|--------|
||||||

#### Схема данных сервиса

#### Коды ошибок сервиса

#### Генерация сервиса

#### Конфигурация сервиса

#### Метрики сервиса
|Метрика|Группы|Описание|
|-------|------|--------|
|`notification-service.count_action`|`action`,`status`|Подсчет числа успешных/неуспешных операций, ранжированных по `action` и `status` (success или fail) |
|`notification-service.execution_time`|`action`|Подсчет времени выполнения операций, ранжированных по `action`|

#### Логирование сервиса
|Уровень|Описание|
|-------|--------|
|`DEBUG`|Отладочные сообщения системы, дебаг системы|
|`INFO`|Информационные сообщения системы, рядовые случаи обработки событий, нормальный ход выполнения|
|`WARN`|Контролируемое ошибка в работе системы, сигнал о контролируемой обработке запроса с ошибкой|
|`ERROR`|Неконтролируемая ошибка в работе системы, ошибка не позволяющая системе работать исправно|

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