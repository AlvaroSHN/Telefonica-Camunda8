package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * LogCompleteWorker - Loga a conclusão do processo
 */
@Component
public class LogCompleteWorker {

    @JobWorker(type = "log-complete", autoComplete = true)
    public Map<String, Object> logComplete(final ActivatedJob job, @Variable String caseId) {
        System.out.println("\n----------------------");     
        System.out.println("[ZEEBE-WORKER] [6] Logar Conclusão - PROCESSO FINALIZADO | time=" + java.time.LocalDateTime.now()); 
        System.out.println("Case ID: " + caseId);
        System.out.println("Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("Thread: " + Thread.currentThread().getName());
        
        Map<String, Object> variables = job.getVariablesAsMap();
        variables.forEach((key, value) -> {
            if (key.contains("completed") || key.contains("timestamp") || 
                key.contains("Handled") || key.contains("Updated") ||
                key.contains("Sent") || key.contains("Compliant")) {
                System.out.println(key + " = " + value);
            }
        });
        
        System.out.println("PROCESSO ZEEBE CONCLUÍDO COM SUCESSO!");
        
        Map<String, Object> result = new HashMap<>();
        result.put("processCompleted", true);
        result.put("completionTimestamp", System.currentTimeMillis());
        
        return result;
    }
}
