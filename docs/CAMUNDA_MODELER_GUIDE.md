# Guia do Camunda Modeler

Este guia explica como usar o Camunda Modeler para criar e editar diagramas BPMN para este projeto.

## 1. Instalação do Camunda Modeler

### Download

1. Acesse: https://camunda.com/download/modeler/
2. Baixe a versão para seu sistema operacional
3. Instale/extraia o aplicativo
4. Execute o Camunda Modeler

## 2. Abrindo os Diagramas do Projeto

1. No Camunda Modeler, clique em **File → Open File**
2. Navegue até o projeto: `crm-orchestration-engine-poc/src/main/resources/bpmn/`
3. Abra `process_status_change.bpmn`

Você verá o diagrama visual do processo:

```
[Start] → [Log Event] → [Validate] → <Gateway> → [Handle Status] → <Merge> → [Notify] → [Update TMForum] → [Log Complete] → [End]
```

## 3. Entendendo os Elementos BPMN

### Start Event (Círculo Verde)
- Ponto de entrada do processo
- Recebe as variáveis passadas pelo `ProcessStarterService`

### Service Task (Retângulo com Engrenagem)
- Executa lógica Java via `JavaDelegate`
- Configurado com `delegateExpression`

### Exclusive Gateway (Losango com X)
- Ponto de decisão
- Usa expressões para rotear o fluxo

### End Event (Círculo Vermelho)
- Finaliza o processo

## 4. Criando um Novo Processo BPMN

### Passo 1: Criar Arquivo

1. **File → New File → BPMN Diagram**
2. Salve como `process_meu_processo.bpmn` em `src/main/resources/bpmn/`

### Passo 2: Configurar o Processo

1. Clique no canvas vazio
2. No painel de propriedades (direita):
   - **Id**: `Process_MeuProcesso` (usado no código Java)
   - **Name**: `Meu Processo Customizado`
   - **Executable**: ✓ (marcado)

### Passo 3: Adicionar Start Event

1. Clique no ícone de círculo na paleta (esquerda)
2. Arraste para o canvas
3. Configure:
   - **Id**: `StartEvent_1`
   - **Name**: `Início`

### Passo 4: Adicionar Service Task

1. Clique no Start Event
2. Clique no ícone de retângulo que aparece
3. Clique no ícone de chave inglesa e selecione **Service Task**
4. Configure:
   - **Id**: `Task_MinhaLogica`
   - **Name**: `[1] Executar Minha Lógica`
   - **Implementation**: `Delegate Expression`
   - **Delegate Expression**: `${meuDelegate}`

### Passo 5: Adicionar End Event

1. Clique no Service Task
2. Clique no ícone de círculo com borda grossa
3. Configure:
   - **Id**: `EndEvent_1`
   - **Name**: `Fim`

### Passo 6: Salvar

1. **File → Save** ou Ctrl+S

## 5. Configurando Service Tasks

### Delegate Expression

Para conectar um Service Task a um bean Spring:

1. Selecione o Service Task
2. No painel de propriedades:
   - **Implementation**: `Delegate Expression`
   - **Delegate Expression**: `${nomeDoBeanSpring}`

Exemplo:
```
Delegate Expression: ${logEventDelegate}
```

Corresponde ao Java:
```java
@Component("logEventDelegate")
public class LogEventDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {
        // Sua lógica
    }
}
```

## 6. Configurando Gateways (Decisões)

### Exclusive Gateway

1. Adicione um Exclusive Gateway após um Service Task
2. Crie múltiplas saídas (Sequence Flows)
3. Para cada saída, configure a condição:

**Clique na seta (Sequence Flow) → Propriedades:**
- **Condition Type**: `Expression`
- **Expression**: `${newStatus == 'IN_PROGRESS'}`

### Expressões Comuns

```
${newStatus == 'IN_PROGRESS'}
${severity == 'CRITICAL'}
${customerTier == 'GOLD'}
${slaRemainingMinutes < 30}
${transitionValid == true}
```

### Default Flow

Para o caminho padrão (quando nenhuma condição é atendida):
1. Selecione o Gateway
2. Em **Default Flow**, selecione a seta que deve ser o padrão

## 7. Variáveis do Processo

As variáveis são passadas pelo `ProcessStarterService` e ficam disponíveis em todo o processo.

### Variáveis Disponíveis

| Variável | Tipo | Descrição |
|----------|------|-----------|
| caseId | String | ID do caso |
| eventType | String | Tipo do evento |
| currentStatus | String | Status atual |
| newStatus | String | Novo status |
| oldStatus | String | Status anterior |
| severity | String | Severidade |
| customerTier | String | Tier do cliente |
| troubleTicketId | String | ID do TroubleTicket TMForum |

### Acessando no Java

```java
public void execute(DelegateExecution execution) {
    String caseId = (String) execution.getVariable("caseId");
    String status = (String) execution.getVariable("newStatus");
    
    // Definir nova variável
    execution.setVariable("minhaVariavel", "valor");
}
```

### Acessando em Expressões BPMN

```
${caseId}
${newStatus == 'RESOLVED'}
${customerTier == 'GOLD' && severity == 'CRITICAL'}
```

## 8. Adicionando DMN (Decision Table)

### Passo 1: Criar Tabela DMN

1. **File → New File → DMN Diagram**
2. Adicione uma Decision Table
3. Configure as colunas de entrada e saída

### Passo 2: Exemplo de DMN para SLA

**Inputs:**
- `customerTier` (String)
- `severity` (String)

**Output:**
- `slaMinutes` (Integer)

**Regras:**
| customerTier | severity | slaMinutes |
|--------------|----------|------------|
| GOLD | CRITICAL | 30 |
| GOLD | MAJOR | 60 |
| GOLD | - | 120 |
| SILVER | CRITICAL | 60 |
| SILVER | - | 240 |
| - | - | 480 |

### Passo 3: Chamar DMN do BPMN

1. Adicione um **Business Rule Task**
2. Configure:
   - **Implementation**: `DMN`
   - **Decision Ref**: `Decision_SLA`
   - **Result Variable**: `slaResult`

## 9. External Task Pattern

Para tarefas de longa duração, use External Tasks:

### No BPMN

1. Adicione um Service Task
2. Configure:
   - **Implementation**: `External`
   - **Topic**: `minha-tarefa-longa`

### Worker Externo (Java)

```java
@Component
public class MeuExternalTaskWorker {
    
    @Autowired
    private ExternalTaskService externalTaskService;
    
    @Scheduled(fixedDelay = 5000)
    public void processarTarefas() {
        List<LockedExternalTask> tasks = externalTaskService
            .fetchAndLock(10, "meu-worker")
            .topic("minha-tarefa-longa", 60000)
            .execute();
        
        for (LockedExternalTask task : tasks) {
            try {
                // Processar tarefa
                Map<String, Object> result = new HashMap<>();
                result.put("resultado", "sucesso");
                
                externalTaskService.complete(task.getId(), result);
            } catch (Exception e) {
                externalTaskService.handleFailure(
                    task.getId(), 
                    e.getMessage(), 
                    3, // retries
                    60000 // retry timeout
                );
            }
        }
    }
}
```

## 10. Dicas e Boas Práticas

### Nomenclatura

- **Process ID**: `Process_NomeDoProcesso` (PascalCase com prefixo)
- **Task ID**: `Task_Descricao` (PascalCase com prefixo)
- **Gateway ID**: `Gateway_Descricao`
- **Delegate**: `nomeDoDelegate` (camelCase)

### Organização Visual

- Mantenha o fluxo da esquerda para direita
- Use pools/lanes para separar responsabilidades
- Agrupe tarefas relacionadas

### Versionamento

- Sempre incremente a versão ao fazer mudanças significativas
- O Camunda mantém histórico de versões automaticamente

### Testes

- Use o Camunda Cockpit para testar processos
- Crie testes unitários para delegates
- Use o endpoint `/api/simulate` para testes de integração

## 11. Troubleshooting

### Processo não encontrado

```
org.camunda.bpm.engine.ProcessEngineException: 
Cannot find process definition with key 'Process_MeuProcesso'
```

**Solução**: Verifique se:
1. O arquivo `.bpmn` está em `src/main/resources/bpmn/`
2. O processo está marcado como `isExecutable="true"`
3. O ID do processo no BPMN corresponde ao usado no código

### Delegate não encontrado

```
Cannot resolve identifier 'meuDelegate'
```

**Solução**: Verifique se:
1. A classe tem `@Component("meuDelegate")`
2. O nome no `@Component` corresponde ao `delegateExpression`
3. A classe implementa `JavaDelegate`

### Variável não encontrada

```
Unknown property used in expression: ${minhaVariavel}
```

**Solução**: Verifique se:
1. A variável foi passada pelo `ProcessStarterService`
2. O nome está correto (case-sensitive)
3. A variável foi definida antes de ser usada
