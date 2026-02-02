package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * TMForum TroubleTicket (TMF621) - Modelo de Trouble Ticket
 * 
 * Este modelo segue a especificação TMForum Open API para Trouble Ticket Management.
 * Referência: https://www.tmforum.org/resources/specification/tmf621-trouble-ticket-api-rest-specification-r19-0-0/
 * 
 * O TroubleTicket representa um registro de um problema ou incidente reportado
 * que precisa ser resolvido.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TroubleTicket {

    // ==================== IDENTIFICAÇÃO ====================
    
    /** Identificador único do trouble ticket */
    private String id;
    
    /** URI de referência para este recurso */
    private String href;
    
    /** Identificador externo do ticket (ex: número do caso no sistema legado) */
    private String externalId;
    
    // ==================== DESCRIÇÃO ====================
    
    /** Nome/título curto do ticket */
    private String name;
    
    /** Descrição detalhada do problema */
    private String description;
    
    /** Tipo de ticket (ex: "complaint", "problem", "request") */
    private String ticketType;
    
    // ==================== STATUS E PRIORIDADE ====================
    
    /** Status atual do ticket seguindo TMForum */
    private TroubleTicketStatusType status;
    
    /** Razão da mudança de status */
    private String statusChangeReason;
    
    /** Data/hora da última mudança de status */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime statusChangeDate;
    
    /** Severidade do problema (1=Critical, 2=Major, 3=Minor, 4=Warning) */
    private String severity;
    
    /** Prioridade de resolução (1=Critical, 2=High, 3=Medium, 4=Low) */
    private String priority;
    
    // ==================== DATAS ====================
    
    /** Data de criação do ticket */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime creationDate;
    
    /** Data esperada de resolução */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime expectedResolutionDate;
    
    /** Data real de resolução */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime resolutionDate;
    
    /** Data da última atualização */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime lastUpdate;
    
    // ==================== RELACIONAMENTOS ====================
    
    /** Canal de origem (ex: "web", "phone", "email") */
    private String channel;
    
    /** Partes relacionadas (cliente, responsável, etc.) */
    private List<RelatedParty> relatedParty;
    
    /** Entidades relacionadas (produto, serviço, recurso) */
    private List<RelatedEntity> relatedEntity;
    
    /** Notas e comentários */
    private List<Note> note;
    
    /** Anexos */
    private List<Attachment> attachment;
    
    // ==================== EXTENSÕES CUSTOMIZADAS ====================
    
    /** Tier do cliente (GOLD, SILVER, BRONZE) - extensão customizada */
    private String customerTier;
    
    /** SLA aplicável */
    private String slaName;
    
    /** Tempo restante do SLA em minutos */
    private Integer slaRemainingMinutes;

    // ==================== CONSTRUCTORS ====================
    
    public TroubleTicket() {}
    
    public TroubleTicket(String id, String externalId, String name) {
        this.id = id;
        this.externalId = externalId;
        this.name = name;
        this.creationDate = OffsetDateTime.now();
        this.lastUpdate = OffsetDateTime.now();
    }

    // ==================== GETTERS E SETTERS ====================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }

    public TroubleTicketStatusType getStatus() { return status; }
    public void setStatus(TroubleTicketStatusType status) { this.status = status; }

    public String getStatusChangeReason() { return statusChangeReason; }
    public void setStatusChangeReason(String statusChangeReason) { this.statusChangeReason = statusChangeReason; }

    public OffsetDateTime getStatusChangeDate() { return statusChangeDate; }
    public void setStatusChangeDate(OffsetDateTime statusChangeDate) { this.statusChangeDate = statusChangeDate; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public OffsetDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(OffsetDateTime creationDate) { this.creationDate = creationDate; }

    public OffsetDateTime getExpectedResolutionDate() { return expectedResolutionDate; }
    public void setExpectedResolutionDate(OffsetDateTime expectedResolutionDate) { this.expectedResolutionDate = expectedResolutionDate; }

    public OffsetDateTime getResolutionDate() { return resolutionDate; }
    public void setResolutionDate(OffsetDateTime resolutionDate) { this.resolutionDate = resolutionDate; }

    public OffsetDateTime getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(OffsetDateTime lastUpdate) { this.lastUpdate = lastUpdate; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public List<RelatedParty> getRelatedParty() { return relatedParty; }
    public void setRelatedParty(List<RelatedParty> relatedParty) { this.relatedParty = relatedParty; }

    public List<RelatedEntity> getRelatedEntity() { return relatedEntity; }
    public void setRelatedEntity(List<RelatedEntity> relatedEntity) { this.relatedEntity = relatedEntity; }

    public List<Note> getNote() { return note; }
    public void setNote(List<Note> note) { this.note = note; }

    public List<Attachment> getAttachment() { return attachment; }
    public void setAttachment(List<Attachment> attachment) { this.attachment = attachment; }

    public String getCustomerTier() { return customerTier; }
    public void setCustomerTier(String customerTier) { this.customerTier = customerTier; }

    public String getSlaName() { return slaName; }
    public void setSlaName(String slaName) { this.slaName = slaName; }

    public Integer getSlaRemainingMinutes() { return slaRemainingMinutes; }
    public void setSlaRemainingMinutes(Integer slaRemainingMinutes) { this.slaRemainingMinutes = slaRemainingMinutes; }

    @Override
    public String toString() {
        return "TroubleTicket{" +
                "id='" + id + '\'' +
                ", externalId='" + externalId + '\'' +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", severity='" + severity + '\'' +
                ", priority='" + priority + '\'' +
                ", customerTier='" + customerTier + '\'' +
                '}';
    }
}
