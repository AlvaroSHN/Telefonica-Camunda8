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
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 2] VALIDATE TRANSITION                      ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   🔄 Transição: " + oldStatus + " → " + newStatus);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        // Simulação de validação de transição
        boolean isValid = validateTransitionLogic(oldStatus, newStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("transitionValid", isValid);
        result.put("step2_completed", true);
        
        if (isValid) {
            System.out.println("   ✅ Transição VÁLIDA!");
        } else {
            System.out.println("   ⚠️ Transição INVÁLIDA (mas continuando para demo)");
        }
        
        return result;
    }
    
    private boolean validateTransitionLogic(String from, String to) {
        if (from == null || from.isEmpty()) return true;
        
        switch (from.toUpperCase()) {
            case "SUBMITTED":
                return true;
            case "ACKNOWLEDGED":
                return !"SUBMITTED".equalsIgnoreCase(to);
            case "IN_PROGRESS":
            case "INPROGRESS":
                return !"SUBMITTED".equalsIgnoreCase(to) && !"ACKNOWLEDGED".equalsIgnoreCase(to);
            case "CLOSED":
                return false;
            default:
                return true;
        }
    }
}
