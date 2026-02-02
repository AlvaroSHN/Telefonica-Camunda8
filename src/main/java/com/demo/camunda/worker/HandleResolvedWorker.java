package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * HandleResolvedWorker - Processa transição para RESOLVED
 */
@Component
public class HandleResolvedWorker {

    @JobWorker(type = "handle-resolved", autoComplete = true)
    public Map<String, Object> handleResolved(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable(name = "slaStartTime") Long slaStartTime) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 3b] HANDLE RESOLVED                         ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   🔧 Executando lógica de RESOLVED:");
        System.out.println("      1. Calculando tempo de resolução...");
        System.out.println("      2. Verificando SLA compliance...");
        System.out.println("      3. Preparando pesquisa de satisfação...");
        
        long startTime = slaStartTime != null ? slaStartTime : System.currentTimeMillis() - 3600000;
        long resolutionTime = System.currentTimeMillis() - startTime;
        boolean slaCompliant = resolutionTime < 14400000; // 4 horas
        
        Map<String, Object> result = new HashMap<>();
        result.put("resolutionTimeMs", resolutionTime);
        result.put("slaCompliant", slaCompliant);
        result.put("statusHandled", "RESOLVED");
        result.put("surveyRequired", true);
        
        System.out.println("      ⏱️ Tempo de resolução: " + (resolutionTime / 60000) + " minutos");
        System.out.println("      " + (slaCompliant ? "✅ SLA cumprido!" : "⚠️ SLA violado!"));
        System.out.println("   ✅ Caso marcado como RESOLVED!");
        
        return result;
    }
}
