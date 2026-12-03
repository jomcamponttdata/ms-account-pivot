# ms-account

Cuentas bancarias: apertura con monto, comisiones, perfiles VIP/PYME, flag primary, movimientos y transferencias.

## Stack y persistencia

- **Stack:** WebFlux + RxJava 3 + R2DBC + Resilience4j + OpenAPI generado
- **Persistencia:** PostgreSQL account_db (accounts, account_holders, account_authorized_signers).
- **Puerto:** 8082
- **Contrato OpenAPI:** ver `src/main/resources/openapi/`

## Endpoints principales

- `POST /api/v1/accounts`
- `GET /api/v1/accounts`
- `GET /api/v1/accounts/{id}`
- `PATCH /api/v1/accounts/{id}/primary`
- `POST /api/v1/accounts/{id}/deposits`
- `POST /api/v1/accounts/{id}/withdrawals`
- `POST /api/v1/accounts/transfers`

## Configuracion

Variables de entorno: `ACCOUNT_SERVICE_PORT, ACCOUNT_DB_PASSWORD, ACCOUNT_R2DBC_URL, CONFIG_SERVER_URL, EUREKA_SERVER_URL, KAFKA_BOOTSTRAP_SERVERS, CUSTOMER_SERVICE_URL, CREDIT_SERVICE_URL, TRANSACTION_SERVICE_URL, ACCOUNT_SNAPSHOT_TTL`.
Los valores por defecto de desarrollo estan en `application.yml`; la configuracion centralizada
en `config-server/src/main/resources/config/` del repositorio de infraestructura.

Publica banking.account.opened.v1 y banking.account.primary-changed.v1. El cambio de principal admite una sola cuenta por titular y补偿 el snapshot anterior en ms-debit-card.

## Arranque

```powershell
.\mvnw.cmd -B -ntp clean package
.\mvnw.cmd -jar target/ms-account-0.0.1-SNAPSHOT.jar
```

## Calidad

```powershell
.\mvnw.cmd -B -ntp checkstyle:check
.\mvnw.cmd -B -ntp verify
```

CI/CD: ver `CI-CD.md`. Instrucciones completas de la plataforma: `InstruccionesParteIII.md` en la raiz.
