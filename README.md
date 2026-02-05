# Camunda 8 (Zeebe) + Spring WebFlux + TMForum TroubleTicket Demo

## Visão Geral

Este projeto demonstra como integrar o **Camunda 8 (Zeebe)** com uma aplicação **Spring WebFlux** de forma 100% não-bloqueante. 

### Por que Camunda 8 em vez de Camunda 7?

| Aspecto | Camunda 7 | Camunda 8 (Zeebe) |
|---------|-----------|-------------------|
| **Comunicação** | JDBC (bloqueante) | gRPC (assíncrono) |
| **Compatibilidade WebFlux** | ❌ Requer workaround | ✅ Nativo |
| **Arquitetura** | Engine embarcado | Engine externo (microserviço) |
| **Escalabilidade** | Vertical | Horizontal |
| **Thread Pool** | Precisa de `boundedElastic()` | Não precisa! |

## Arquitetura

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              FLUXO DE EVENTOS                               │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────┐    ┌──────────────────┐    ┌─────────────────────────┐    │
│  │   Kafka     │───▶│ ReactiveKafka    │───▶│   Event Dispatcher      │    │
│  │   Topic     │    │ Consumer         │    │   (Centralizador)       │    │
│  └─────────────┘    └──────────────────┘    └───────────┬─────────────┘    │
│                                                         │                   │
│                                                         ▼                   │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                    Process Starter Service                          │   │
│  │  ┌────────────────────────────────────────────────────────────────┐ │   │
│  │  │  // CAMUNDA 8: Totalmente assíncrono via gRPC!                 │ │   │
│  │  │  Mono.fromFuture(() ->                                         │ │   │
│  │  │      zeebeClient.newCreateInstanceCommand()                    │ │   │
│  │  │          .bpmnProcessId(processId)                             │ │   │
│  │  │          .variables(variables)                                 │ │   │
│  │  │          .send()                                               │ │   │
│  │  │          .toCompletableFuture()                                │ │   │
│  │  │  )                                                             │ │   │
│  │  │  // NÃO precisa de boundedElastic()!                           │ │   │
│  │  └────────────────────────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                         │                   │
│                                                         ▼ (gRPC)            │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                      ZEEBE ENGINE (Externo)                         │   │
│  │  ┌─────────┐   ┌─────────┐   ┌─────────┐   ┌─────────┐             │   │
│  │  │ Task 1  │──▶│ Task 2  │──▶│ Task 3  │──▶│ Task N  │             │   │
│  │  │  Log    │   │Validate │   │ Handle  │   │Complete │             │   │
│  │  └─────────┘   └─────────┘   └─────────┘   └─────────┘             │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                         │                   │
│                                                         ▼ (gRPC)            │
│  ┌─────────────────────────────────────────────────────────────────────┐   │
│  │                      JOB WORKERS (@JobWorker)                       │   │
│  │  Executam a lógica de negócio de forma assíncrona                   │   │
│  └─────────────────────────────────────────────────────────────────────┘   │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Estrutura do Projeto

```
crm-orchestration-engine-poc/
├── pom.xml                                    # Dependências Camunda 8
├── README.md
├── docker-compose.yml                         # Zeebe + Operate
└── src/
    └── main/
        ├── java/com/demo/camunda/
        │   ├── CamundaWebfluxDemoApplication.java
        │   ├── consumer/
        │   │   └── ReactiveKafkaConsumer.java
        │   ├── controller/
        │   │   └── SimulationController.java
        │   ├── dispatcher/
        │   │   └── EventDispatcher.java
        │   ├── model/                         # TMForum TroubleTicket
        │   │   ├── TroubleTicket.java
        │   │   ├── CaseUpdateEvent.java
        │   │   └── ...
        │   ├── service/
        │   │   ├── ProcessStarterService.java # Usa ZeebeClient
        │   │   └── TroubleTicketTransformer.java
        │   └── worker/                        # @JobWorker (não JavaDelegate!)
        │       ├── GenericWorker.java
        │       ├── LogEventWorker.java
        │       ├── ValidateTransitionWorker.java
        │       ├── HandleInProgressWorker.java
        │       ├── HandleResolvedWorker.java
        │       ├── HandleOtherStatusWorker.java
        │       ├── NotifyWorker.java
        │       ├── UpdateTMForumWorker.java
        │       └── LogCompleteWorker.java
        └── resources/
            ├── application.yml
            └── bpmn/
                ├── process_status_change.bpmn  # Formato Zeebe
                └── process_generic_update.bpmn
```

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker (para rodar o Zeebe)

## Como Executar

### 1. Iniciar o Zeebe com Docker

```bash
# Opção simples: apenas Zeebe
docker run -d --name zeebe -p 26500:26500 camunda/zeebe:8.4.0

# Opção completa: Zeebe + Operate (interface web)
docker-compose up -d
```

### 2. Compilar e executar a aplicação

```bash
cd crm-orchestration-engine-poc
mvn clean compile
mvn spring-boot:run
```

### 3. Testar via API de simulação

```bash
# Teste padrão
curl http://localhost:8080/api/simulate

# Mudança de status
curl "http://localhost:8080/api/simulate/status-change?caseId=CASE-001&oldStatus=OPEN&newStatus=IN_PROGRESS&tier=GOLD"

# Novo caso
curl "http://localhost:8080/api/simulate/new-case?tier=GOLD&severity=HIGH"
```

## Diferenças de Código: Camunda 7 vs Camunda 8

### Service Task no BPMN

**Camunda 7:**
```xml
<bpmn:serviceTask id="Task_1" 
    camunda:delegateExpression="${myDelegate}">
```

**Camunda 8 (Zeebe):**
```xml
<bpmn:serviceTask id="Task_1">
  <bpmn:extensionElements>
    <zeebe:taskDefinition type="my-task-type" />
  </bpmn:extensionElements>
</bpmn:serviceTask>
```

### Lógica de Negócio

**Camunda 7 (JavaDelegate):**
```java
@Component("myDelegate")
public class MyDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {
        String var = (String) execution.getVariable("myVar");
        execution.setVariable("result", "done");
    }
}
```

**Camunda 8 (@JobWorker):**
```java
@Component
public class MyWorker {
    @JobWorker(type = "my-task-type", autoComplete = true)
    public Map<String, Object> execute(
            ActivatedJob job,
            @Variable String myVar) {
        
        Map<String, Object> result = new HashMap<>();
        result.put("result", "done");
        return result;
    }
}
```

### Iniciar Processo

**Camunda 7 (bloqueante):**
```java
// PRECISA de boundedElastic() para não bloquear!
Mono.fromCallable(() -> 
    runtimeService.startProcessInstanceByKey(processKey, variables)
)
.subscribeOn(Schedulers.boundedElastic())
```

**Camunda 8 (assíncrono nativo):**
```java
// NÃO precisa de boundedElastic()!
Mono.fromFuture(() ->
    zeebeClient.newCreateInstanceCommand()
        .bpmnProcessId(processId)
        .variables(variables)
        .send()
        .toCompletableFuture()
)
```

## Docker Compose (Zeebe + Operate)

Crie um arquivo `docker-compose.yml`:

```yaml
version: '3.8'
services:
  zeebe:
    image: camunda/zeebe:8.4.0
    ports:
      - "26500:26500"
    environment:
      - ZEEBE_BROKER_EXPORTERS_ELASTICSEARCH_CLASSNAME=io.camunda.zeebe.exporter.ElasticsearchExporter
      - ZEEBE_BROKER_EXPORTERS_ELASTICSEARCH_ARGS_URL=http://elasticsearch:9200

  operate:
    image: camunda/operate:8.4.0
    ports:
      - "8081:8080"
    environment:
      - CAMUNDA_OPERATE_ZEEBE_GATEWAYADDRESS=zeebe:26500
      - CAMUNDA_OPERATE_ELASTICSEARCH_URL=http://elasticsearch:9200
    depends_on:
      - zeebe
      - elasticsearch

  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.9.1
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"
```

## Condições no Gateway (FEEL vs UEL)

**Camunda 7 (UEL):**
```
${newStatus == 'IN_PROGRESS'}
```

**Camunda 8 (FEEL):**
```
=newStatus = "IN_PROGRESS"
```

## TMForum TroubleTicket (TMF621)

O modelo segue a especificação TMForum:

| Campo | Tipo | Descrição |
|-------|------|-----------|
| id | String | Identificador único |
| externalId | String | ID do sistema legado (caseId) |
| status | TroubleTicketStatusType | Status TMForum |
| severity | String | 1=Critical, 2=Major, 3=Minor |
| customerTier | String | GOLD, SILVER, BRONZE |

## Referências

- [Camunda 8 Documentation](https://docs.camunda.io/)
- [Zeebe Java Client](https://docs.camunda.io/docs/apis-tools/java-client/)
- [Spring Zeebe](https://github.com/camunda-community-hub/spring-zeebe)
- [FEEL Expression Language](https://docs.camunda.io/docs/components/modeler/feel/what-is-feel/)
- [TMForum TMF621](https://www.tmforum.org/resources/specification/tmf621-trouble-ticket-api-rest-specification-r19-0-0/)
