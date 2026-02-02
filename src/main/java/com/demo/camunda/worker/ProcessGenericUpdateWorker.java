package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * ProcessGenericUpdateWorker - Processa atualizações genéricas
 */
@Component
public class ProcessGenericUpdateWorker {

    @JobWorker(type = "process-generic-update", autoComplete = true)
    public Map<String, Object> processGenericUpdate(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String eventType) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER] PROCESS GENERIC UPDATE                     ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   🏷️  Event Type: " + eventType);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   🔧 Processando atualização genérica...");
        System.out.println("      1. Registrando evento no histórico");
        System.out.println("      2. Atualizando cache");
        System.out.println("      3. Notificando sistemas interessados");
        
        Map<String, Object> result = new HashMap<>();
        result.put("genericUpdateProcessed", true);
        result.put("processedAt", System.currentTimeMillis());
        
        System.out.println("   ✅ Atualização genérica processada!");
        
        return result;
    }
}
