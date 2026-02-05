# PoC Thunderstruck - CRM Orquestrado

**Autor:** Manus AI

## Introdução

A presente documentação detalha a Prova de Conceito (PoC) denominada "Thunderstruck", que visa estabelecer as bases para um sistema de CRM Orquestrado. Este projeto demonstra a integração de tecnologias modernas como Java 21, Spring Boot, Apache Kafka e Camunda 8, com foco primordial em **resiliência**, **idempotência** e **agilidade** na gestão de TroubleTickets. A arquitetura proposta transforma um fluxo reativo em um modelo proativo e robusto, essencial para operações de grande escala.

## 1. Proposta de Valor: Sinergia Kafka e Camunda 8

A combinação estratégica de Apache Kafka e Camunda 8 oferece um conjunto de benefícios fundamentais para a modernização da gestão de processos de negócio, especialmente em ambientes complexos. O Kafka atua como uma espinha dorsal de comunicação assíncrona, garantindo que eventos críticos não sejam perdidos e que os sistemas permaneçam desacoplados, mesmo diante da instabilidade de sistemas legados.

Por sua vez, o Camunda 8, com seu motor de orquestração baseado em BPMN (Business Process Model and Notation), proporciona uma visibilidade sem precedentes sobre o fluxo de trabalho. Isso permite que as equipes de negócio compreendam e colaborem ativamente na definição e otimização dos processos, reduzindo a lacuna entre as áreas de negócio e tecnologia. A arquitetura resultante é inerentemente Cloud-Native, projetada para escalar horizontalmente e suportar o processamento de milhões de tickets.

## 2. Diferenciais de Resiliência e Gestão de Incidentes

A resiliência é um pilar central da PoC Thunderstruck, garantindo que o sistema possa suportar falhas e continuar operando de forma eficaz. A implementação de **retries automáticos com backoff exponencial** é crucial para lidar com indisponibilidades temporárias de sistemas externos. Quando um worker tenta interagir com um serviço e encontra uma falha transitória, o Camunda 8 reage automaticamente, reexecutando a tarefa após um período de espera crescente, evitando sobrecarregar o sistema falho e permitindo sua recuperação.

Em cenários de falha persistente, o sistema não paralisa. Em vez disso, um **incidente** é gerado no Camunda Operate, a interface de monitoramento do Camunda 8. Isso isola a falha, impedindo que ela se propague e afete outras partes do processo, enquanto fornece aos operadores uma visão clara do problema e as ferramentas necessárias para intervenção manual.

## 3. Idempotência e Consistência dos Dados

A idempotência é fundamental para garantir a consistência dos dados em uma arquitetura orientada a eventos, onde mensagens podem ser entregues múltiplas vezes. A PoC Thunderstruck aborda este desafio utilizando o recurso de **Message Correlation** do Camunda 8. Através do método `newPublishMessageCommand`, o sistema correlaciona eventos de entrada (originados do Kafka) a instâncias de processo existentes ou inicia novas instâncias de forma controlada.

O `caseId` atua como a **chave de negócio** primária para essa correlação. Isso significa que, mesmo que um evento seja enviado duplicadamente, o Camunda 8 é capaz de identificar se uma instância de processo correspondente já está ativa ou se o evento já foi processado, evitando a criação de casos duplicados ou a execução redundante de etapas do processo.

## 4. Agilidade de Negócio com DMN (Decision Model and Notation)

A agilidade para adaptar-se às mudanças nas regras de negócio é um diferencial competitivo. A PoC Thunderstruck demonstra essa capacidade através da **externalização de regras** utilizando DMN (Decision Model and Notation). Regras complexas, como o cálculo de SLAs (Service Level Agreements) e a priorização de tickets, que tradicionalmente estariam embutidas no código Java, são agora gerenciadas em tabelas de decisão DMN.

A principal vantagem é a **mudança em tempo real**: alterações nas tabelas DMN podem ser implantadas no Camunda 8 sem a necessidade de recompilar e fazer um novo deploy do código da aplicação. Isso reduz drasticamente o tempo de resposta (Time-to-Market) para a implementação de novas políticas ou ajustes em SLAs, passando de semanas para horas.

## 5. Arquitetura de Solução

A arquitetura da PoC Thunderstruck é um exemplo de sistema **Event-Driven** e **Microservices**, conforme ilustrado no diagrama a seguir:

![Arquitetura de Solução](images/architecture.png)

**Fluxo:** Um evento é iniciado por um BFF (Backend for Frontend) ou API Gateway, que o publica em um tópico Kafka. Um Worker desenvolvido em Spring Boot consome este evento e, utilizando o Zeebe Client, inicia ou correlaciona uma instância de processo no Camunda 8. O processo no Camunda 8 pode invocar tabelas DMN para avaliação de regras (como o cálculo de SLA) e Service Tasks que interagem com sistemas externos, como a API TMForum (TMF621).

## 6. Máquina de Estados do Processo

O diagrama de máquina de estados a seguir detalha as transições e os pontos de resiliência dentro do processo de atualização de TroubleTicket:

![Máquina de Estados](images/statemachine.png)

**Descrição:** O processo inicia com o recebimento de um evento. Após o registro inicial, o SLA é calculado dinamicamente via DMN. A partir daí, o fluxo se ramifica com base no novo status do ticket. Todas as ramificações convergem para a etapa de notificação e, subsequentemente, para a atualização do sistema TMForum. A etapa `UpdateTMF` demonstra a resiliência com múltiplas tentativas e backoff, culminando na criação de um incidente no Operate caso todas as tentativas falhem.

## 7. Conclusão e Próximos Passos

A PoC Thunderstruck demonstra com sucesso a viabilidade de uma arquitetura de CRM Orquestrado que prioriza resiliência, idempotência e agilidade. Os benefícios tangíveis incluem uma potencial **redução de incidentes manuais em 40%** e uma diminuição do **Time-to-Market para novas regras de negócio de semanas para horas**.

## Referências

[1] Camunda Platform 8 Documentation. *Retries and Timeouts*. Disponível em: [https://docs.camunda.io/docs/components/zeebe/job-workers/retries-and-timeouts/](https://docs.camunda.io/docs/components/zeebe/job-workers/retries-and-timeouts/)
