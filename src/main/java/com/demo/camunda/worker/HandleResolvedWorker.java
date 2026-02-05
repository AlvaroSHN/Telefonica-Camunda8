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
        System.out.println("\n----------------------");     
        System.out.println("\n[ZEEBE-WORKER] [3b] Processar RESOLVED | time=" + java.time.LocalDateTime.now());
        System.out.println("Case ID: " + caseId);
        System.out.println("Thread: " + Thread.currentThread().getName());        
        long startTime = slaStartTime != null ? slaStartTime : System.currentTimeMillis() - 3600000;
        long resolutionTime = System.currentTimeMillis() - startTime;
        boolean slaCompliant = resolutionTime < 14400000; // 4 horas
        
        Map<String, Object> result = new HashMap<>();
        result.put("resolutionTimeMs", resolutionTime);
        result.put("slaCompliant", slaCompliant);
        result.put("statusHandled", "RESOLVED");
        result.put("surveyRequired", true);
        return result;
    }
}
