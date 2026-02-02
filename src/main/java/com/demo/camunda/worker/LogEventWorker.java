package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * LogEventWorker - Worker que loga o início do processamento BPMN
 * 
 * CAMUNDA 8 (Zeebe):
 * - Usa @JobWorker em vez de JavaDelegate
 * - Comunicação via gRPC (assíncrona)
 * - Variáveis são injetadas via @Variable ou job.getVariablesAsMap()
 * - Retorna Map<String, Object> para atualizar variáveis do processo
 */
@Component
public class LogEventWorker {

    /**
     * Worker que processa o job "log-event"
     * 
     * @param job O job ativado pelo Zeebe
     * @param caseId Variável injetada automaticamente
     * @param eventType Variável injetada automaticamente
     * @return Map com variáveis a serem atualizadas no processo
     */
    @JobWorker(type = "log-event", autoComplete = true)
    public Map<String, Object> logEvent(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String eventType) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 1] LOG EVENT                                ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        System.out.println("   🎯 Job Key: " + job.getKey());
        System.out.println("   📋 Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("   🔧 BPMN Process ID: " + job.getBpmnProcessId());
        System.out.println("   📍 Element ID: " + job.getElementId());
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   📦 VARIÁVEIS DO PROCESSO:");
        Map<String, Object> variables = job.getVariablesAsMap();
        variables.forEach((key, value) -> {
            System.out.println("      • " + key + " = " + value);
        });
        
        // Retornar variáveis atualizadas
        Map<String, Object> result = new HashMap<>();
        result.put("step1_completed", true);
        result.put("step1_timestamp", System.currentTimeMillis());
        
        System.out.println("\n   ✅ Worker 1 concluído - Evento logado com sucesso!");
        
        return result;
    }
}
