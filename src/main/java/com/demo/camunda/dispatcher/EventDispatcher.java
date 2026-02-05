package com.demo.camunda.dispatcher;

import com.demo.camunda.model.*;
import com.demo.camunda.service.ProcessStarterService;
import com.demo.camunda.service.TroubleTicketTransformer;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * EventDispatcher - Refatorado para usar Início Idempotente via Message Correlation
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

    public Mono<String> dispatch(CaseUpdateEvent event) {
        System.out.println("\n----------------------");     
        System.out.println("EVENT DISPATCHER - PROCESSAMENTO IDEMPOTENTE " + java.time.LocalDateTime.now());       
        TroubleTicket troubleTicket = troubleTicketTransformer.transform(event);
        Map<String, Object> processVariables = createProcessVariables(event, troubleTicket);
        
        // Roteamento para o processo de mudança de status (IDEMPOTENTE)
        if (event.hasFieldChanged("status")) {
            String newStatus = event.getNewValue("status");
            processVariables.put("newStatus", newStatus);
            
            System.out.println("Iniciando fluxo de status de forma IDEMPOTENTE via Mensagem");
            return processStarterService.startProcessIdempotent(
                "Message_StatusUpdate", 
                event.getCaseId(), 
                processVariables
            );
        }

        // Fallback para outros tipos de evento
        return processStarterService.startProcess("Process_GenericUpdate", processVariables);
    }

    private Map<String, Object> createProcessVariables(CaseUpdateEvent event, TroubleTicket troubleTicket) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("caseId", event.getCaseId());
        variables.put("troubleTicketId", troubleTicket.getId());
        variables.put("currentStatus", troubleTicket.getStatus() != null ? troubleTicket.getStatus().getValue() : "unknown");
        variables.put("severity", troubleTicket.getSeverity());
        variables.put("customerTier", troubleTicket.getCustomerTier());
        return variables;
    }
}
