# Bank Reconciliation

Sistema de conciliação bancária que compara lançamentos internos com extratos externos e identifica divergências.

## Stack
- Java 21 + Spring Boot 3.3
- PostgreSQL (histórico de conciliações e auditoria)
- Spring Batch (processamento de grandes volumes)
- Apache Kafka (ingestão de lançamentos)
- Flyway (migrations)
- OpenAPI/Swagger

## Funcionalidades
- Ingestão de lançamentos internos via Kafka ou upload CSV
- Ingestão de extrato externo via API ou upload CSV
- Algoritmo de conciliação por valor, data e identificador
- Classificação: CONCILIADO, DIVERGENTE, NAO_ENCONTRADO
- Geração de relatório em CSV
- Histórico de conciliações com auditoria completa
- Job agendado para conciliação diária automática

## Como rodar

### Pré-requisitos
```bash
docker-compose up -d postgres kafka
```

### Rodando a aplicação
```bash
./mvnw spring-boot:run
```

### Endpoints
Acesse a documentação em: http://localhost:8085/swagger-ui.html

## Fluxo de conciliação
```
POST /api/reconciliation/start
        ↓
   Spring Batch Job iniciado
        ↓
   Step 1 - Reader: carrega lançamentos internos
   Step 2 - Reader: carrega extrato externo
        ↓
   Processor: compara e classifica cada item
        ↓
   Writer: persiste resultado no PostgreSQL
        ↓
   GET /api/reconciliation/{id}/report → CSV
```

## Estrutura do projeto
```
src/main/java/com/bank/bankreconciliation/
├── controller/
├── service/
├── batch/
│   ├── job/
│   ├── reader/
│   ├── processor/
│   └── writer/
├── domain/
│   ├── entity/
│   └── enums/
├── repository/
├── kafka/
├── dto/
└── exception/
```
