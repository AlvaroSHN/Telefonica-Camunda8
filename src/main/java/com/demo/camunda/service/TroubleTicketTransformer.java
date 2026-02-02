package com.demo.camunda.service;

import com.demo.camunda.model.*;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * TroubleTicketTransformer - Transforma eventos internos para TMForum TroubleTicket
 * 
 * Este serviço é responsável por:
 * 1. Converter o CaseUpdateEvent para o formato TMForum
 * 2. Enriquecer com dados adicionais
 * 3. Calcular SLAs baseado no customerTier
 * 
 * O output deste transformer segue 100% a especificação TMForum TMF621
 */
@Service
public class TroubleTicketTransformer {

    /**
     * Transforma um CaseUpdateEvent em um TroubleTicket TMForum
     */
    public TroubleTicket transform(CaseUpdateEvent event) {
        System.out.println("\n   ╔════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [TRANSFORMER] Convertendo para TMForum TroubleTicket  ║");
        System.out.println("   ╚════════════════════════════════════════════════════════╝");
        
        // Se já temos um snapshot, usar como base
        TroubleTicket ticket = event.getTroubleTicketSnapshot();
        
        if (ticket == null) {
            System.out.println("      📝 Criando novo TroubleTicket a partir do evento...");
            ticket = new TroubleTicket();
            ticket.setId(UUID.randomUUID().toString());
            ticket.setExternalId(event.getCaseId());
            ticket.setCreationDate(OffsetDateTime.now());
        } else {
            System.out.println("      📝 Usando snapshot existente do TroubleTicket...");
        }
        
        // Atualizar campos baseado no evento
        ticket.setLastUpdate(event.getTimestamp());
        
        // Mapear status se alterado
        if (event.hasFieldChanged("status")) {
            String newStatus = event.getNewValue("status");
            TroubleTicketStatusType tmfStatus = mapToTMForumStatus(newStatus);
            ticket.setStatus(tmfStatus);
            ticket.setStatusChangeDate(event.getTimestamp());
            ticket.setStatusChangeReason("Atualizado via evento: " + event.getEventId());
            System.out.println("      🔄 Status mapeado: " + newStatus + " → " + tmfStatus);
        }
        
        // Mapear severidade se alterado
        if (event.hasFieldChanged("severity")) {
            String newSeverity = event.getNewValue("severity");
            ticket.setSeverity(mapSeverity(newSeverity));
            ticket.setPriority(calculatePriority(newSeverity, ticket.getCustomerTier()));
            System.out.println("      🎯 Severidade mapeada: " + newSeverity);
            System.out.println("      📊 Prioridade calculada: " + ticket.getPriority());
        }
        
        // Mapear customerTier se alterado
        if (event.hasFieldChanged("customerTier")) {
            String newTier = event.getNewValue("customerTier");
            ticket.setCustomerTier(newTier);
            
            // Recalcular SLA baseado no novo tier
            calculateSLA(ticket, newTier);
            System.out.println("      👤 Customer Tier atualizado: " + newTier);
        }
        
        // Garantir que temos valores default
        if (ticket.getCustomerTier() == null) {
            ticket.setCustomerTier("BRONZE");
        }
        if (ticket.getSeverity() == null) {
            ticket.setSeverity("3"); // Minor
        }
        if (ticket.getStatus() == null) {
            ticket.setStatus(TroubleTicketStatusType.SUBMITTED);
        }
        
        // Calcular SLA se ainda não foi calculado
        if (ticket.getSlaName() == null) {
            calculateSLA(ticket, ticket.getCustomerTier());
        }
        
        // Adicionar nota sobre a transformação
        if (ticket.getNote() == null) {
            ticket.setNote(new ArrayList<>());
        }
        Note transformNote = new Note("System", 
            "Transformado para TMForum via evento " + event.getEventId());
        ticket.getNote().add(transformNote);
        
        // Definir canal
        if (event.getChannel() != null) {
            ticket.setChannel(event.getChannel());
        }
        
        // Gerar href
        ticket.setHref("/troubleTicket/" + ticket.getId());
        
        System.out.println("      ✅ Transformação concluída!");
        System.out.println("      📋 TroubleTicket ID: " + ticket.getId());
        System.out.println("      🔗 External ID (Case): " + ticket.getExternalId());
        
        return ticket;
    }

    /**
     * Mapeia status interno para TMForum TroubleTicketStatusType
     */
    private TroubleTicketStatusType mapToTMForumStatus(String internalStatus) {
        if (internalStatus == null) return TroubleTicketStatusType.SUBMITTED;
        
        switch (internalStatus.toUpperCase()) {
            case "OPEN":
            case "NEW":
            case "CREATED":
                return TroubleTicketStatusType.SUBMITTED;
            
            case "ACKNOWLEDGED":
            case "ACCEPTED":
                return TroubleTicketStatusType.ACKNOWLEDGED;
            
            case "IN_PROGRESS":
            case "WORKING":
            case "ASSIGNED":
                return TroubleTicketStatusType.IN_PROGRESS;
            
            case "PENDING":
            case "WAITING":
            case "ON_HOLD":
                return TroubleTicketStatusType.PENDING;
            
            case "HELD":
            case "PAUSED":
                return TroubleTicketStatusType.HELD;
            
            case "RESOLVED":
            case "FIXED":
                return TroubleTicketStatusType.RESOLVED;
            
            case "CLOSED":
            case "COMPLETED":
                return TroubleTicketStatusType.CLOSED;
            
            case "CANCELLED":
            case "CANCELED":
                return TroubleTicketStatusType.CANCELLED;
            
            case "REJECTED":
                return TroubleTicketStatusType.REJECTED;
            
            default:
                System.out.println("      ⚠️ Status desconhecido: " + internalStatus + ", usando SUBMITTED");
                return TroubleTicketStatusType.SUBMITTED;
        }
    }

    /**
     * Mapeia severidade para formato TMForum (1-4)
     */
    private String mapSeverity(String severity) {
        if (severity == null) return "3";
        
        switch (severity.toUpperCase()) {
            case "CRITICAL":
            case "1":
                return "1";
            case "MAJOR":
            case "HIGH":
            case "2":
                return "2";
            case "MINOR":
            case "MEDIUM":
            case "3":
                return "3";
            case "WARNING":
            case "LOW":
            case "4":
                return "4";
            default:
                return "3";
        }
    }

    /**
     * Calcula prioridade baseado em severidade e tier do cliente
     */
    private String calculatePriority(String severity, String customerTier) {
        int severityLevel = 3;
        try {
            severityLevel = Integer.parseInt(mapSeverity(severity));
        } catch (NumberFormatException e) {
            // usar default
        }
        
        int tierBoost = 0;
        if ("GOLD".equalsIgnoreCase(customerTier)) {
            tierBoost = 2;
        } else if ("SILVER".equalsIgnoreCase(customerTier)) {
            tierBoost = 1;
        }
        
        int priority = Math.max(1, severityLevel - tierBoost);
        return String.valueOf(priority);
    }

    /**
     * Calcula SLA baseado no tier do cliente
     */
    private void calculateSLA(TroubleTicket ticket, String customerTier) {
        int slaMinutes;
        String slaName;
        
        switch (customerTier != null ? customerTier.toUpperCase() : "BRONZE") {
            case "GOLD":
                slaMinutes = 60; // 1 hora
                slaName = "SLA_GOLD_PREMIUM";
                break;
            case "SILVER":
                slaMinutes = 240; // 4 horas
                slaName = "SLA_SILVER_STANDARD";
                break;
            case "BRONZE":
            default:
                slaMinutes = 480; // 8 horas
                slaName = "SLA_BRONZE_BASIC";
                break;
        }
        
        ticket.setSlaName(slaName);
        ticket.setSlaRemainingMinutes(slaMinutes);
        
        // Calcular data esperada de resolução
        ticket.setExpectedResolutionDate(
            OffsetDateTime.now().plusMinutes(slaMinutes)
        );
        
        System.out.println("      ⏱️  SLA calculado: " + slaName + " (" + slaMinutes + " min)");
    }
}
