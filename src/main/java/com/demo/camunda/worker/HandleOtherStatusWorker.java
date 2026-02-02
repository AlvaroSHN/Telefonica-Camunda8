package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * HandleOtherStatusWorker - Processa outros status
 */
@Component
public class HandleOtherStatusWorker {

    @JobWorker(type = "handle-other-status", autoComplete = true)
    public Map<String, Object> handleOtherStatus(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String newStatus) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 3c] HANDLE OTHER STATUS                     ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   🔄 Novo Status: " + newStatus);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   🔧 Executando lógica genérica de status:");
        System.out.println("      1. Registrando mudança de status...");
        System.out.println("      2. Atualizando histórico...");
        
        Map<String, Object> result = new HashMap<>();
        result.put("statusHandled", newStatus);
        
        System.out.println("   ✅ Status " + newStatus + " processado!");
        
        return result;
    }
}
