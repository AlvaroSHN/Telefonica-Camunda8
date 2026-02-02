package com.demo.camunda.dispatcher;

import com.demo.camunda.model.*;
import com.demo.camunda.service.ProcessStarterService;
import com.demo.camunda.service.TroubleTicketTransformer;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * EventDispatcher - O CENTRALIZADOR DE FUNÇÕES
 * 
 * Este é o "cérebro" da arquitetura que recebe TODOS os eventos de alteração
 * e decide qual processo Camunda deve ser iniciado.
 * 
 * FLUXO:
 * 1. Recebe CaseUpdateEvent do Kafka Consumer
 * 2. Analisa quais campos foram alterados
 * 3. Transforma para TMForum TroubleTicket (se necessário)
 * 4. Roteia para o processo BPMN apropriado
 * 
 * Console.logs em cada etapa para você entender a ordem de execução!
 */
@Service
public class EventDispatcher {

    private final ProcessStarterService processStarterService;
    private final TroubleTicketTransformer troubleTicketTransformer;

    public EventDispatcher(ProcessStarterService processStarterService,
                          TroubleTicketTransformer troubleTicketTransformer) {
        this.processStarterService = processStarterService;
        this.troubleTicketTransformer = troubleTicketTransformer;
    }

    /**
     * Método principal que recebe o evento e decide o que fazer
     */
    public Mono<String> dispatch(CaseUpdateEvent event) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  [2] EVENT DISPATCHER - CENTRALIZADOR RECEBEU EVENTO         ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("   📥 Event ID: " + event.getEventId());
        System.out.println("   📋 Case ID: " + event.getCaseId());
        System.out.println("   🏷️  Event Type: " + event.getEventType());
        System.out.println("   🔄 Campos alterados: " + 
            (event.getChangedFields() != null ? event.getChangedFields().keySet() : "nenhum"));
        System.out.println("   📡 Origem: " + event.getSource());
        System.out.println("   ⏰ Timestamp: " + event.getTimestamp());
        
        // PASSO 2.1: Transformar para TMForum TroubleTicket
        System.out.println("\n   [2.1] 🔄 Transformando para TMForum TroubleTicket...");
        TroubleTicket troubleTicket = troubleTicketTransformer.transform(event);
        System.out.println("   ✅ TroubleTicket criado: " + troubleTicket.getId());
        System.out.println("   📊 Status TMForum: " + troubleTicket.getStatus());
        System.out.println("   🎯 Severidade: " + troubleTicket.getSeverity());
        System.out.println("   👤 Customer Tier: " + troubleTicket.getCustomerTier());
        
        // PASSO 2.2: Decidir qual processo iniciar baseado no tipo de evento e campos alterados
        System.out.println("\n   [2.2] 🧠 Analisando regras de roteamento...");
        
        return routeEvent(event, troubleTicket);
    }

    /**
     * Lógica de roteamento - decide qual processo BPMN iniciar
     */
    private Mono<String> routeEvent(CaseUpdateEvent event, TroubleTicket troubleTicket) {
        
        // Preparar variáveis base para o processo Camunda
        Map<String, Object> processVariables = createProcessVariables(event, troubleTicket);
        
        // REGRA 1: Novo caso criado
        if (event.getEventType() == EventType.CASE_CREATED) {
            System.out.println("   📌 REGRA MATCH: Novo caso criado");
            System.out.println("   ➡️  Iniciando processo: Process_NewCase");
            return processStarterService.startProcess("Process_NewCase", processVariables);
        }
        
        // REGRA 2: Status mudou
        if (event.hasFieldChanged("status")) {
            String oldStatus = event.getOldValue("status");
            String newStatus = event.getNewValue("status");
            System.out.println("   📌 REGRA MATCH: Status alterado");
            System.out.println("   🔀 Transição: " + oldStatus + " → " + newStatus);
            
            processVariables.put("oldStatus", oldStatus);
            processVariables.put("newStatus", newStatus);
            
            // Sub-regra: Se foi para CLOSED, processo diferente
            if ("CLOSED".equalsIgnoreCase(newStatus) || "closed".equalsIgnoreCase(newStatus)) {
                System.out.println("   ➡️  Iniciando processo: Process_CaseClosed");
                return processStarterService.startProcess("Process_CaseClosed", processVariables);
            }
            
            System.out.println("   ➡️  Iniciando processo: Process_StatusChange");
            return processStarterService.startProcess("Process_StatusChange", processVariables);
        }
        
        // REGRA 3: Severidade mudou
        if (event.hasFieldChanged("severity")) {
            String oldSeverity = event.getOldValue("severity");
            String newSeverity = event.getNewValue("severity");
            System.out.println("   📌 REGRA MATCH: Severidade alterada");
            System.out.println("   🔀 Transição: " + oldSeverity + " → " + newSeverity);
            
            processVariables.put("oldSeverity", oldSeverity);
            processVariables.put("newSeverity", newSeverity);
            
            // Se severidade aumentou para CRITICAL, escalar
            if ("CRITICAL".equalsIgnoreCase(newSeverity) || "1".equals(newSeverity)) {
                System.out.println("   🚨 ESCALAÇÃO: Severidade crítica detectada!");
                System.out.println("   ➡️  Iniciando processo: Process_CriticalEscalation");
                return processStarterService.startProcess("Process_CriticalEscalation", processVariables);
            }
            
            System.out.println("   ➡️  Iniciando processo: Process_SeverityChange");
            return processStarterService.startProcess("Process_SeverityChange", processVariables);
        }
        
        // REGRA 4: Customer Tier mudou
        if (event.hasFieldChanged("customerTier")) {
            String oldTier = event.getOldValue("customerTier");
            String newTier = event.getNewValue("customerTier");
            System.out.println("   📌 REGRA MATCH: Customer Tier alterado");
            System.out.println("   🔀 Transição: " + oldTier + " → " + newTier);
            
            processVariables.put("oldCustomerTier", oldTier);
            processVariables.put("newCustomerTier", newTier);
            
            System.out.println("   ➡️  Iniciando processo: Process_TierChange");
            return processStarterService.startProcess("Process_TierChange", processVariables);
        }
        
        // REGRA 5: SLA Warning
        if (event.getEventType() == EventType.SLA_WARNING) {
            System.out.println("   📌 REGRA MATCH: SLA Warning");
            System.out.println("   ⚠️  SLA próximo de expirar!");
            System.out.println("   ➡️  Iniciando processo: Process_SLAWarning");
            return processStarterService.startProcess("Process_SLAWarning", processVariables);
        }
        
        // REGRA 6: SLA Breached
        if (event.getEventType() == EventType.SLA_BREACHED) {
            System.out.println("   📌 REGRA MATCH: SLA Breached");
            System.out.println("   🚨 SLA VIOLADO!");
            System.out.println("   ➡️  Iniciando processo: Process_SLABreach");
            return processStarterService.startProcess("Process_SLABreach", processVariables);
        }
        
        // REGRA 7: Atribuição de caso
        if (event.hasFieldChanged("assignee") || event.getEventType() == EventType.CASE_ASSIGNED) {
            System.out.println("   📌 REGRA MATCH: Caso atribuído");
            System.out.println("   ➡️  Iniciando processo: Process_CaseAssignment");
            return processStarterService.startProcess("Process_CaseAssignment", processVariables);
        }
        
        // REGRA DEFAULT: Atualização genérica
        System.out.println("   📌 REGRA DEFAULT: Atualização genérica");
        System.out.println("   ➡️  Iniciando processo: Process_GenericUpdate");
        return processStarterService.startProcess("Process_GenericUpdate", processVariables);
    }

    /**
     * Cria o mapa de variáveis para passar ao processo Camunda
     * Estas variáveis estarão disponíveis para DMN e Service Tasks
     */
    private Map<String, Object> createProcessVariables(CaseUpdateEvent event, TroubleTicket troubleTicket) {
        System.out.println("\n   [2.3] 📦 Preparando variáveis para o processo Camunda...");
        
        Map<String, Object> variables = new HashMap<>();
        
        // Dados do evento
        variables.put("eventId", event.getEventId());
        variables.put("eventType", event.getEventType().name());
        variables.put("eventSource", event.getSource());
        variables.put("eventTimestamp", event.getTimestamp().toString());
        
        // Dados do CASE/TroubleTicket
        variables.put("caseId", event.getCaseId());
        variables.put("troubleTicketId", troubleTicket.getId());
        variables.put("ticketName", troubleTicket.getName());
        variables.put("ticketDescription", troubleTicket.getDescription());
        
        // Status e Prioridade (para DMN)
        variables.put("currentStatus", troubleTicket.getStatus() != null ? 
            troubleTicket.getStatus().getValue() : "unknown");
        variables.put("severity", troubleTicket.getSeverity());
        variables.put("priority", troubleTicket.getPriority());
        
        // Customer Tier (para DMN de SLA)
        variables.put("customerTier", troubleTicket.getCustomerTier());
        
        // SLA Info
        variables.put("slaName", troubleTicket.getSlaName());
        variables.put("slaRemainingMinutes", troubleTicket.getSlaRemainingMinutes());
        
        // Canal de origem
        variables.put("channel", troubleTicket.getChannel());
        
        // Snapshot completo como JSON (para casos complexos)
        variables.put("troubleTicketJson", troubleTicket.toString());
        
        System.out.println("   ✅ Variáveis preparadas:");
        variables.forEach((key, value) -> 
            System.out.println("      • " + key + " = " + value));
        
        return variables;
    }
}
