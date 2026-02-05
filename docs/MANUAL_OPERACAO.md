# Manual de Operação: Gestão de Incidentes na PoC Thunderstruck

**Autor:** Manus AI

## Introdução

Este documento fornece um guia prático para operadores que necessitam gerenciar incidentes gerados pela PoC "Thunderstruck" no **Camunda Operate**.

## 1. Identificação de Incidentes

Os incidentes na PoC Thunderstruck são predominantemente originados no worker `update-tmforum`. Quando todas as tentativas de reprocessamento (retries) são esgotadas sem sucesso, um incidente é criado no Camunda Operate.

**Sintomas Visuais no Camunda Operate:**
A instância do processo aparecerá com um ícone de falha (círculo vermelho). A mensagem de erro comum para demonstração é:
> "FALHA CRÍTICA: Sistema TMForum indisponível após 3 tentativas. Requer intervenção manual."

## 2. Procedimentos para Resolução

### 2.1. Análise da Causa Raiz
1.  **Acessar a Instância:** Clique na instância do processo com erro.
2.  **Aba de Incidentes:** Verifique o `Error Message` e o `Stacktrace`.
3.  **Inspecionar Variáveis:** Verifique se o `caseId` contém a substring "FAIL" (indicando falha simulada).

### 2.2. Ações Corretivas
*   **Opção 1: Correção e Retry:** Edite a variável (e.g., remova "FAIL" do `caseId`) e clique no botão **Retries**.
*   **Opção 2: Retry Após Resolução Externa:** Se a falha foi temporária no sistema legado, apenas clique em **Retry** após a normalização do serviço externo.

## 3. Prevenção e Monitoramento
*   Acompanhe o dashboard do Operate para identificar padrões de incidentes.
*   Ajuste os parâmetros de **Backoff** e **Retries** conforme necessário para melhorar a resiliência do sistema [1].

## Referências
[1] Camunda Platform 8 Documentation. *Retries and Timeouts*. Disponível em: [https://docs.camunda.io/docs/components/zeebe/job-workers/retries-and-timeouts/](https://docs.camunda.io/docs/components/zeebe/job-workers/retries-and-timeouts/)
