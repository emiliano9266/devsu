# Prueba técnica Devsu: Arquitectura de Microservicios

Repositorio: https://github.com/emiliano9266/devsu

## Levantar y apagar

```bash
docker compose up -d --build
```

```bash
docker compose down -v
```

## Arquitectura

```mermaid
flowchart LR
    client([Cliente HTTP])

    subgraph personSvc [person-service :8080]
        personApi["/api/clientes"]
    end

    subgraph accountSvc [account-service :8081]
        accountApi["/api/cuentas<br/>/api/movimientos<br/>/api/reportes"]
        listener["@SqsListener"]
    end

    subgraph localstack [LocalStack]
        sns[["SNS topic<br/>customer-events"]]
        sqs[["SQS queue<br/>account-customer-events"]]
    end

    subgraph postgres [PostgreSQL]
        customerDb[("customer_db<br/>person, customer")]
        accountDb[("account_db<br/>customer, account, movement")]
    end

    client --> personApi
    client --> accountApi
    personApi --> customerDb
    personApi -- "CustomerEvent<br/>CREATED / UPDATED / DELETED" --> sns
    sns -- "suscripción" --> sqs
    sqs --> listener
    listener --> accountDb
    accountApi --> accountDb
```

## Postman

[postman_collection.json](postman_collection.json)

La colección crea sus propios datos, así que necesita la base limpia: ejecutar `docker compose down -v` antes de levantar.

## Rendimiento, escalabilidad y resiliencia

- **Escalabilidad:** servicios stateless con base propia, que se replican por separado.
- **Resiliencia:** comunicación asíncrona SNS → SQS con reintentos; `account` guarda su copia de clientes y sigue operando aunque `person` esté caído.
- **Consistencia:** lock pesimista al registrar movimientos, evitando condiciones de carrera.
- **Rendimiento:** el reporte usa solo datos locales e índices por cuenta y fecha, sin llamadas entre servicios.
