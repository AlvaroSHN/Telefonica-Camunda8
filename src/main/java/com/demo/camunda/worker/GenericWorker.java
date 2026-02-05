package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;

@Component
public class GenericWorker {

    private static final Logger log = LoggerFactory.getLogger(GenericWorker.class);
    private static final String WORKER_NAME = "GenericWorker";

    @JobWorker(type = "script")
    public void handleScriptTask(final JobClient client, final ActivatedJob job) {
        System.out.println("\n----------------------");     
        System.out.println("[ZEEBE-WORKER] [3] Mapear SLA | time=" + java.time.LocalDateTime.now());
        // ===========================
        // Captura de Variáveis de Entrada
        // ===========================
        Map<String, Object> inputVariables = job.getVariablesAsMap();
        Object slaResultInput = inputVariables.get("slaResult_input");

        // ===========================
        // Correlation Context (MDC)
        // ===========================
        MDC.put("worker", WORKER_NAME);
        MDC.put("jobKey", String.valueOf(job.getKey()));
        MDC.put("processInstanceKey", String.valueOf(job.getProcessInstanceKey()));
        MDC.put("bpmnProcessId", job.getBpmnProcessId());
        MDC.put("elementId", job.getElementId());
        MDC.put("slaResult_input", String.valueOf(slaResultInput));

        try {
            log.info("Worker iniciado | jobType={} | slaResult_input={}", 
                     job.getType(), slaResultInput);

            // Regra de negócio simples
            boolean mappingSuccess = (slaResultInput != null);

            Map<String, Object> outputVariables = Map.of(
                "mapeamentoRealizado", mappingSuccess,
                "dataProcessamento", OffsetDateTime.now().toString(),
                "workerResponsavel", "GenericWorker-Java",
                "slaHours", 1,
                "slaName", "Retorno slaName"
            );

            // Finaliza o Job no Zeebe
            client.newCompleteCommand(job.getKey())
                  .variables(outputVariables)
                  .send()
                  .join();

            log.info("Worker finalizado com sucesso");

        } catch (Exception ex) {
            log.error("Erro ao processar job | message={}", ex.getMessage(), ex);
            throw ex;
        } finally {
            MDC.clear();
        }
    }
}