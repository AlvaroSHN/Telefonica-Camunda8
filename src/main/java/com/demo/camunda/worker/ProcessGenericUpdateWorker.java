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
        System.out.println("\n[ZEEBE-WORKER] PROCESS GENERIC UPDATE| time=" + java.time.LocalDateTime.now());    
        System.out.println("Case ID: " + caseId);
        System.out.println("Event Type: " + eventType);
        System.out.println("Thread: " + Thread.currentThread().getName());
        System.out.println("\n    Processando atualização genérica...");
        
        Map<String, Object> result = new HashMap<>();
        result.put("genericUpdateProcessed", true);
        result.put("processedAt", System.currentTimeMillis());
        
        System.out.println("Atualização genérica processada!");
        
        return result;
    }
}
