package com.demo.camunda.model;

/**
 * TMForum TroubleTicket Status Types (TMF621)
 * 
 * Estados possíveis de um Trouble Ticket seguindo a especificação TMForum.
 */
public enum TroubleTicketStatusType {
    
    /** Ticket foi submetido mas ainda não foi aceito para processamento */
    SUBMITTED("submitted"),
    
    /** Ticket foi aceito e está na fila para processamento */
    ACKNOWLEDGED("acknowledged"),
    
    /** Ticket está sendo ativamente trabalhado */
    IN_PROGRESS("inProgress"),
    
    /** Ticket está aguardando informação ou ação externa */
    PENDING("pending"),
    
    /** Ticket está em espera (pausado) */
    HELD("held"),
    
    /** Problema foi resolvido, aguardando confirmação do cliente */
    RESOLVED("resolved"),
    
    /** Ticket foi fechado com sucesso */
    CLOSED("closed"),
    
    /** Ticket foi cancelado */
    CANCELLED("cancelled"),
    
    /** Ticket foi rejeitado */
    REJECTED("rejected");
    
    private final String value;
    
    TroubleTicketStatusType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    /**
     * Converte uma string para o enum correspondente
     */
    public static TroubleTicketStatusType fromValue(String value) {
        for (TroubleTicketStatusType status : values()) {
            if (status.value.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status desconhecido: " + value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}
