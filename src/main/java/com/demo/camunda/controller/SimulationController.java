package com.demo.camunda.controller;

import com.demo.camunda.consumer.ReactiveKafkaConsumer;
import com.demo.camunda.model.*;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * SimulationController - Controller para simular eventos e testar o fluxo
 * 
 * Este controller permite testar toda a arquitetura sem precisar de Kafka real.
 * Você pode chamar os endpoints via curl ou browser para ver os logs
 */
@RestController
@RequestMapping("/api/simulate")
public class SimulationController {

    private final ReactiveKafkaConsumer kafkaConsumer;

    public SimulationController(ReactiveKafkaConsumer kafkaConsumer) {
        this.kafkaConsumer = kafkaConsumer;
    }

    /**
     * Endpoint principal de simulação
     * 
     * GET /api/simulate
     * 
     * Simula um evento de mudança de status com valores padrão
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> simulateDefault() {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    SIMULAÇÃO DE EVENTO INICIADA                          ║");
        System.out.println("║                                                                          ║");
        System.out.println("║  Este é um teste do fluxo completo:                                      ║");
        System.out.println("║  Kafka Consumer → Event Dispatcher → Process Starter → Camunda BPMN     ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════╝");
        
        CaseUpdateEvent event = createSampleEvent(
            "CASE-" + System.currentTimeMillis(),
            EventType.STATUS_CHANGED,
            "OPEN", "IN_PROGRESS",
            "GOLD",
            "HIGH"
        );
        
        return processAndRespond(event);
    }

    /**
     * Simula mudança de status
     * 
     * GET /api/simulate/status-change?caseId=CASE-001&oldStatus=OPEN&newStatus=IN_PROGRESS&tier=GOLD
     */
    @GetMapping("/status-change")
    public Mono<Map<String, Object>> simulateStatusChange(
            @RequestParam(defaultValue = "CASE-001") String caseId,
            @RequestParam(defaultValue = "OPEN") String oldStatus,
            @RequestParam(defaultValue = "IN_PROGRESS") String newStatus,
            @RequestParam(defaultValue = "SILVER") String tier) {
        
        System.out.println("\n🎯 Simulando MUDANÇA DE STATUS");
        System.out.println("   Case: " + caseId + " | " + oldStatus + " → " + newStatus + " | Tier: " + tier);
        
        CaseUpdateEvent event = createSampleEvent(caseId, EventType.STATUS_CHANGED, oldStatus, newStatus, tier, "MEDIUM");
        return processAndRespond(event);
    }

    /**
     * Simula mudança de severidade
     * 
     * GET /api/simulate/severity-change?caseId=CASE-001&oldSeverity=LOW&newSeverity=CRITICAL&tier=GOLD
     */
    @GetMapping("/severity-change")
    public Mono<Map<String, Object>> simulateSeverityChange(
            @RequestParam(defaultValue = "CASE-002") String caseId,
            @RequestParam(defaultValue = "LOW") String oldSeverity,
            @RequestParam(defaultValue = "CRITICAL") String newSeverity,
            @RequestParam(defaultValue = "GOLD") String tier) {
        
        System.out.println("\n🎯 Simulando MUDANÇA DE SEVERIDADE");
        System.out.println("   Case: " + caseId + " | " + oldSeverity + " → " + newSeverity + " | Tier: " + tier);
        
        CaseUpdateEvent event = new CaseUpdateEvent(caseId, EventType.PRIORITY_CHANGED);
        event.setSource("SimulationController");
        event.setCorrelationId(UUID.randomUUID().toString());
        event.setModifiedBy("test-user");
        event.setChannel("API");
        
        Map<String, FieldChange> changes = new HashMap<>();
        changes.put("severity", new FieldChange(oldSeverity, newSeverity));
        event.setChangedFields(changes);
        
        // Criar snapshot do TroubleTicket
        TroubleTicket ticket = new TroubleTicket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setExternalId(caseId);
        ticket.setName("Ticket de Teste - Severidade");
        ticket.setSeverity(newSeverity);
        ticket.setCustomerTier(tier);
        ticket.setStatus(TroubleTicketStatusType.IN_PROGRESS);
        event.setTroubleTicketSnapshot(ticket);
        
        return processAndRespond(event);
    }

    /**
     * Simula mudança de customer tier
     * 
     * GET /api/simulate/tier-change?caseId=CASE-001&oldTier=BRONZE&newTier=GOLD
     */
    @GetMapping("/tier-change")
    public Mono<Map<String, Object>> simulateTierChange(
            @RequestParam(defaultValue = "CASE-003") String caseId,
            @RequestParam(defaultValue = "BRONZE") String oldTier,
            @RequestParam(defaultValue = "GOLD") String newTier) {
        
        System.out.println("\n🎯 Simulando MUDANÇA DE CUSTOMER TIER");
        System.out.println("   Case: " + caseId + " | " + oldTier + " → " + newTier);
        
        CaseUpdateEvent event = new CaseUpdateEvent(caseId, EventType.CASE_UPDATED);
        event.setSource("SimulationController");
        event.setCorrelationId(UUID.randomUUID().toString());
        event.setModifiedBy("test-user");
        event.setChannel("API");
        
        Map<String, FieldChange> changes = new HashMap<>();
        changes.put("customerTier", new FieldChange(oldTier, newTier));
        event.setChangedFields(changes);
        
        TroubleTicket ticket = new TroubleTicket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setExternalId(caseId);
        ticket.setName("Ticket de Teste - Tier");
        ticket.setCustomerTier(newTier);
        ticket.setStatus(TroubleTicketStatusType.IN_PROGRESS);
        event.setTroubleTicketSnapshot(ticket);
        
        return processAndRespond(event);
    }

    /**
     * Simula criação de novo caso
     * 
     * GET /api/simulate/new-case?tier=GOLD&severity=HIGH
     */
    @GetMapping("/new-case")
    public Mono<Map<String, Object>> simulateNewCase(
            @RequestParam(defaultValue = "SILVER") String tier,
            @RequestParam(defaultValue = "MEDIUM") String severity) {
        
        String caseId = "CASE-NEW-" + System.currentTimeMillis();
        
        System.out.println("\n🎯 Simulando CRIAÇÃO DE NOVO CASO");
        System.out.println("   Case: " + caseId + " | Tier: " + tier + " | Severity: " + severity);
        
        CaseUpdateEvent event = new CaseUpdateEvent(caseId, EventType.CASE_CREATED);
        event.setSource("SimulationController");
        event.setCorrelationId(UUID.randomUUID().toString());
        event.setModifiedBy("test-user");
        event.setChannel("API");
        
        TroubleTicket ticket = new TroubleTicket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setExternalId(caseId);
        ticket.setName("Novo Ticket de Teste");
        ticket.setDescription("Ticket criado via simulação");
        ticket.setCustomerTier(tier);
        ticket.setSeverity(severity);
        ticket.setStatus(TroubleTicketStatusType.SUBMITTED);
        ticket.setCreationDate(OffsetDateTime.now());
        event.setTroubleTicketSnapshot(ticket);
        
        return processAndRespond(event);
    }

    /**
     * Simula SLA warning
     */
    @GetMapping("/sla-warning")
    public Mono<Map<String, Object>> simulateSLAWarning(
            @RequestParam(defaultValue = "CASE-SLA-001") String caseId,
            @RequestParam(defaultValue = "GOLD") String tier) {
        
        System.out.println("\n🎯 Simulando SLA WARNING");
        System.out.println("   Case: " + caseId + " | Tier: " + tier);
        
        CaseUpdateEvent event = new CaseUpdateEvent(caseId, EventType.SLA_WARNING);
        event.setSource("SLAMonitor");
        event.setCorrelationId(UUID.randomUUID().toString());
        
        TroubleTicket ticket = new TroubleTicket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setExternalId(caseId);
        ticket.setName("Ticket com SLA próximo");
        ticket.setCustomerTier(tier);
        ticket.setStatus(TroubleTicketStatusType.IN_PROGRESS);
        ticket.setSlaRemainingMinutes(15); // 15 minutos restantes
        event.setTroubleTicketSnapshot(ticket);
        
        return processAndRespond(event);
    }

    /**
     * Endpoint para enviar evento customizado via POST
     * 
     * POST /api/simulate/custom
     * Body: CaseUpdateEvent JSON
     */
    @PostMapping("/custom")
    public Mono<Map<String, Object>> simulateCustomEvent(@RequestBody CaseUpdateEvent event) {
        System.out.println("\n🎯 Simulando EVENTO CUSTOMIZADO");
        System.out.println("   Event: " + event);
        
        if (event.getEventId() == null) {
            event.setEventId(UUID.randomUUID().toString());
        }
        if (event.getTimestamp() == null) {
            event.setTimestamp(OffsetDateTime.now());
        }
        
        return processAndRespond(event);
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private CaseUpdateEvent createSampleEvent(String caseId, EventType eventType, 
            String oldStatus, String newStatus, String tier, String severity) {
        
        CaseUpdateEvent event = new CaseUpdateEvent(caseId, eventType);
        event.setSource("SimulationController");
        event.setCorrelationId(UUID.randomUUID().toString());
        event.setModifiedBy("test-user");
        event.setChannel("API");
        
        // Campos alterados
        Map<String, FieldChange> changes = new HashMap<>();
        changes.put("status", new FieldChange(oldStatus, newStatus));
        event.setChangedFields(changes);
        
        // Snapshot do TroubleTicket
        TroubleTicket ticket = new TroubleTicket();
        ticket.setId(UUID.randomUUID().toString());
        ticket.setExternalId(caseId);
        ticket.setName("Ticket de Teste - " + caseId);
        ticket.setDescription("Ticket criado para demonstração do fluxo");
        ticket.setTicketType("problem");
        ticket.setCustomerTier(tier);
        ticket.setSeverity(severity);
        ticket.setChannel("API");
        
        try {
            ticket.setStatus(TroubleTicketStatusType.fromValue(newStatus));
        } catch (Exception e) {
            ticket.setStatus(TroubleTicketStatusType.IN_PROGRESS);
        }
        
        event.setTroubleTicketSnapshot(ticket);
        
        return event;
    }

    private Mono<Map<String, Object>> processAndRespond(CaseUpdateEvent event) {
        long startTime = System.currentTimeMillis();
        
        return kafkaConsumer.processEvent(event)
                .map(processId -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("processInstanceId", processId);
                    response.put("caseId", event.getCaseId());
                    response.put("eventType", event.getEventType().name());
                    response.put("eventId", event.getEventId());
                    response.put("durationMs", System.currentTimeMillis() - startTime);
                    response.put("message", "Evento processado com sucesso! Veja os logs no console.");
                    return response;
                })
                .onErrorResume(error -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", error.getMessage());
                    response.put("caseId", event.getCaseId());
                    response.put("durationMs", System.currentTimeMillis() - startTime);
                    return Mono.just(response);
                });
    }
}
