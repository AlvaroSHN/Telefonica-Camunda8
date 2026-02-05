package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * HandleInProgressWorker - Processa transição para IN_PROGRESS com delay
 */
@Component
public class HandleInProgressWorker {

    @JobWorker(type = "handle-in-progress", autoComplete = true)
    public Map<String, Object> handleInProgress(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String customerTier) {
        
        System.out.println("\n----------------------");             
        System.out.println("[ZEEBE-WORKER] [3a] Iniciando processamento IN_PROGRESS | " + java.time.LocalDateTime.now());
        
        try {
            // O "pulo do gato": faz a thread esperar 15 segundos
            System.out.println("Aguardando 15 segundos para simular processamento...");
            TimeUnit.SECONDS.sleep(15); 
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("A espera foi interrompida: " + e.getMessage());
        }

        System.out.println("Case ID: " + caseId);
        System.out.println("Thread: " + Thread.currentThread().getName());
        
        Map<String, Object> result = new HashMap<>();
        result.put("assignedAgent", "agent-" + System.currentTimeMillis() % 100);
        result.put("slaStartTime", System.currentTimeMillis());
        result.put("statusHandled", "IN_PROGRESS");
        
        System.out.println("Caso movido para IN_PROGRESS com sucesso! | " + java.time.LocalDateTime.now());
        
        return result;
    }
}