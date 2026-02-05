package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * CaseUpdateEvent - Evento genérico que captura QUALQUER alteração em um CASE
 * 
 * Este evento é publicado no Kafka sempre que um CASE é modificado.
 * O payload contém um mapa de campos alterados, permitindo que o
 * EventDispatcher (centralizador) decida qual processo iniciar.
 * 
 * IMPORTANTE: Este é o "trigger" que dispara toda a lógica de negócio!
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CaseUpdateEvent {

    // ==================== IDENTIFICAÇÃO DO EVENTO ====================
    
    /** ID único do evento (para idempotência e rastreamento) */
    private String eventId;
    
    /** ID do CASE que foi alterado */
    private String caseId;
    
    /** Tipo do evento para roteamento de primeiro nível */
    private EventType eventType;
    
    /** Timestamp do evento */
    //@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime timestamp;
    
    /** Sistema/serviço que originou o evento */
    private String source;
    
    /** ID de correlação para rastreamento distribuído */
    private String correlationId;
    
    // ==================== PAYLOAD ====================
    
    /**
     * Mapa de campos alterados.
     * Chave: nome do campo (ex: "status", "severity", "customerTier")
     * Valor: objeto FieldChange com oldValue e newValue
     * 
     * Exemplo:
     * {
     *   "status": { "oldValue": "OPEN", "newValue": "IN_PROGRESS" },
     *   "severity": { "oldValue": "LOW", "newValue": "HIGH" }
     * }
     */
    private Map<String, FieldChange> changedFields;
    
    /** 
     * Snapshot completo do TroubleTicket após a alteração (TMForum format)
     * Usado para passar contexto completo ao processo Camunda
     */
    private TroubleTicket troubleTicketSnapshot;
    
    // ==================== METADADOS ====================
    
    /** Usuário que realizou a alteração */
    private String modifiedBy;
    
    /** Canal de origem da alteração (API, UI, System) */
    private String channel;
    
    /** Versão do schema do evento */
    private String schemaVersion = "1.0";

    // ==================== CONSTRUCTORS ====================
    
    public CaseUpdateEvent() {
        this.timestamp = OffsetDateTime.now();
    }
    
    public CaseUpdateEvent(String caseId, EventType eventType) {
        this();
        this.caseId = caseId;
        this.eventType = eventType;
        this.eventId = java.util.UUID.randomUUID().toString();
    }

    // ==================== MÉTODOS UTILITÁRIOS ====================
    
    /**
     * Verifica se um campo específico foi alterado
     */
    public boolean hasFieldChanged(String fieldName) {
        return changedFields != null && changedFields.containsKey(fieldName);
    }
    
    /**
     * Obtém o novo valor de um campo alterado
     */
    public String getNewValue(String fieldName) {
        if (hasFieldChanged(fieldName)) {
            return changedFields.get(fieldName).getNewValue();
        }
        return null;
    }
    
    /**
     * Obtém o valor antigo de um campo alterado
     */
    public String getOldValue(String fieldName) {
        if (hasFieldChanged(fieldName)) {
            return changedFields.get(fieldName).getOldValue();
        }
        return null;
    }

    // ==================== GETTERS E SETTERS ====================

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getCaseId() { return caseId; }
    public void setCaseId(String caseId) { this.caseId = caseId; }

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public Map<String, FieldChange> getChangedFields() { return changedFields; }
    public void setChangedFields(Map<String, FieldChange> changedFields) { this.changedFields = changedFields; }

    public TroubleTicket getTroubleTicketSnapshot() { return troubleTicketSnapshot; }
    public void setTroubleTicketSnapshot(TroubleTicket troubleTicketSnapshot) { this.troubleTicketSnapshot = troubleTicketSnapshot; }

    public String getModifiedBy() { return modifiedBy; }
    public void setModifiedBy(String modifiedBy) { this.modifiedBy = modifiedBy; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public String getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(String schemaVersion) { this.schemaVersion = schemaVersion; }

    @Override
    public String toString() {
        return "CaseUpdateEvent{" +
                "eventId='" + eventId + '\'' +
                ", caseId='" + caseId + '\'' +
                ", eventType=" + eventType +
                ", changedFields=" + (changedFields != null ? changedFields.keySet() : "[]") +
                ", source='" + source + '\'' +
                '}';
    }
}
