Domain model:

    ● Product

    ● Category

    ● Warehouse


Relations:

    ● Product can have one or many Categories.

    ● Categories can have 0 or many Products.

    ● Product must have one or many Warehouses.

    ● Category can have sub category or super category.


Implement a backoffice application which support:

    ● Pagination

    ● Search / CRUD endpoints:

        o Product

            ▪ By code (unique)
            ▪ By name
            ▪ By price range (from 100$ to 200$)
            ▪ By category code
            ▪ By warehouse code

        o Category

            ▪ By code (unique)
            ▪ By name

        o Warehouse

            ▪ By code (unique)
            ▪ By name
            ▪ By location (unique)
            ▪ By product code

    ● CRUD operations for all entities (Create, read, update, delete)

    ● Auth for REST endpoints


DTO naming convention:

    ● Request DTOs (sent to API): *CreateRequest, *UpdateRequest
    ● Response DTOs (returned from API): *Response
    ● Auth DTOs: LoginRequest, LoginResponse, SignupRequest

Application should expose REST API to perform operations above (JSON format).
All endpoints should be secured. Provide tests for verifying functionality for all application layers from DAO to controllers.


Technologies used:

    ● Spring Boot

    ● Spring Data JPA

    ● Spring Security

    ● Spring MVC

    ● Spring Test

    ● TestContainers

    ● PostgreSQL

    ● Liquibase

    ● MapStruct

    ● Caffeine (in-memory caching)

    ● Micrometer / Prometheus (metrics and monitoring)

    ● Micrometer Tracing / Brave / Zipkin (distributed tracing)

    ● Springdoc OpenAPI (API documentation)
