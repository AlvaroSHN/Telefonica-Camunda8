package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * HandleInProgressWorker - Processa transição para IN_PROGRESS
 */
@Component
public class HandleInProgressWorker {

    @JobWorker(type = "handle-in-progress", autoComplete = true)
    public Map<String, Object> handleInProgress(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String customerTier) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 3a] HANDLE IN_PROGRESS                      ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   👤 Customer Tier: " + customerTier);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   🔧 Executando lógica de IN_PROGRESS:");
        System.out.println("      1. Atribuindo caso ao próximo agente disponível...");
        System.out.println("      2. Iniciando timer de SLA...");
        System.out.println("      3. Enviando notificação ao cliente...");
        
        Map<String, Object> result = new HashMap<>();
        result.put("assignedAgent", "agent-" + System.currentTimeMillis() % 100);
        result.put("slaStartTime", System.currentTimeMillis());
        result.put("statusHandled", "IN_PROGRESS");
        
        System.out.println("   ✅ Caso movido para IN_PROGRESS com sucesso!");
        
        return result;
    }
}
