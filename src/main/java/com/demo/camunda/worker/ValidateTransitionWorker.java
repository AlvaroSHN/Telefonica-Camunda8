package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * ValidateTransitionWorker - Valida se a transição de status é permitida
 */
@Component
public class ValidateTransitionWorker {

    @JobWorker(type = "validate-transition", autoComplete = true)
    public Map<String, Object> validateTransition(
            final ActivatedJob job,
            @Variable(name = "oldStatus") String oldStatus,
            @Variable(name = "newStatus") String newStatus,
            @Variable(name = "caseId") String caseId) {
        System.out.println("\n[ZEEBE-WORKER-2] VALIDATE TRANSITION | time=" + java.time.LocalDateTime.now());
        System.out.println("Case ID: " + caseId);
        System.out.println("Transição: " + oldStatus + " → " + newStatus);
        System.out.println("Thread: " + Thread.currentThread().getName());
        
        // Simulação de validação de transição
        boolean isValid = validateTransitionLogic(oldStatus, newStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("transitionValid", isValid);
        result.put("step2_completed", true);
        
        if (isValid) {
            System.out.println("Transição VÁLIDA!");
        } else {
            System.out.println("Transição INVÁLIDA (mas continuando para demo)");
        }
        
        return result;
    }
    
    private boolean validateTransitionLogic(String from, String to) {
    if (from == null || from.isEmpty()) return true;
    if (to == null || to.isEmpty()) return false; // Não aceita destino vazio

    String current = from.toUpperCase();
    String next = to.toUpperCase();

    // Regra de Negócio: Máquina de Estados Finita
    return switch (current) {
        case "SUBMITTED" -> 
            next.equals("ACKNOWLEDGED") || next.equals("IN_PROGRESS");
        
        case "ACKNOWLEDGED" -> 
            next.equals("IN_PROGRESS") || next.equals("REJECTED");
        
        case "IN_PROGRESS", "INPROGRESS" -> 
            next.equals("RESOLVED") || next.equals("PENDING");
        
        case "RESOLVED" -> 
            next.equals("CLOSED");
        
        case "CLOSED" -> 
            false; // Uma vez fechado, não muda mais (Imutabilidade)
            
        default -> {
            System.out.println("[VALIDAÇÃO] Status de origem desconhecido: " + current);
            yield false; // Se não conheço, bloqueio por segurança
        }
    };
}

}
