package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * UpdateTMForumWorker - Refatorado para RESILIÊNCIA e Geração de Incidentes
 */
@Component
public class UpdateTMForumWorker {

    @JobWorker(type = "update-tmforum", autoComplete = false)
    public void updateTMForum(
            final JobClient client,
            final ActivatedJob job,
            @Variable String troubleTicketId,
            @Variable String caseId) {
        System.out.println("\n----------------------");        
        System.out.println("[ZEEBE-WORKER] [5] Atualizar TroubleTicket TMForum (RESILIENCE MODE)| time=" + java.time.LocalDateTime.now());        
        System.out.println("Case ID: " + caseId);
        System.out.println("Retries Restantes: " + job.getRetries());

        // SIMULAÇÃO DE INCIDENTE (Resiliência)
        if (caseId != null && caseId.contains("FAIL")) {
            System.err.println("[SIMULAÇÃO DE FALHA] Erro de conexão com TMForum!");
            
            int retries = job.getRetries() - 1;
            if (retries > 0) {
                client.newFailCommand(job.getKey())
                    .retries(retries)
                    .errorMessage("Erro de conexão temporário com o sistema legado (TMF621)")
                    .retryBackoff(java.time.Duration.ofSeconds(10))
                    .send()
                    .join();
                 System.out.println("Aplicando Backoff... Tentando novamente em breve.");
            } else {
                client.newFailCommand(job.getKey())
                    .retries(0)
                    .errorMessage("FALHA CRÍTICA: Sistema TMForum indisponível após 3 tentativas. Requer intervenção manual.")
                    .send()
                    .join();
                System.err.println("Retries esgotados! Criando INCIDENTE no Camunda Operate.");
            }
            return;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("tmforumUpdated", true);
        result.put("lastUpdate", OffsetDateTime.now().toString());

        client.newCompleteCommand(job.getKey())
            .variables(result)
            .send()
            .join();
            
        System.out.println("TroubleTicket atualizado com sucesso!");
    }
}
