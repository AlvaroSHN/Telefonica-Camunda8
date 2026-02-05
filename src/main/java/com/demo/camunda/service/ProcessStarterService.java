package com.demo.camunda.service;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import io.camunda.zeebe.client.api.response.PublishMessageResponse;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * ProcessStarterService - Serviço refatorado para resiliência e idempotência no Zeebe
 */
@Service
public class ProcessStarterService {

    private final ZeebeClient zeebeClient;

    public ProcessStarterService(ZeebeClient zeebeClient) {
        this.zeebeClient = zeebeClient;
    }

    /**
     * Inicia um processo usando Message Correlation para garantir IDEMPOTÊNCIA.
     */
    public Mono<String> startProcessIdempotent(String messageName, String correlationKey, Map<String, Object> variables) {
        System.out.println("\n----------------------");     
        System.out.println("[ZEEBE] IDEMPOTENT STARTER (MESSAGE CORRELATION) " + java.time.LocalDateTime.now());   
        System.out.println("Message Name: " + messageName);
        System.out.println("Correlation Key (CaseId): " + correlationKey);
        return Mono.fromFuture(() ->
            zeebeClient
                .newPublishMessageCommand()
                .messageName(messageName)
                .correlationKey(correlationKey)
                .variables(variables)
                .send()
                .toCompletableFuture()
        )
        .map(PublishMessageResponse::getMessageKey)
        .map(String::valueOf)
        .doOnSuccess(key -> System.out.println("Mensagem correlacionada com sucesso! Key: " + key));
    }

    /**
     * Inicia um processo no Zeebe de forma assíncrona
     */
    public Mono<String> startProcess(String processId, Map<String, Object> variables) {
        return Mono.fromFuture(() -> 
            zeebeClient
                .newCreateInstanceCommand()
                .bpmnProcessId(processId)
                .latestVersion()
                .variables(variables)
                .send()
                .toCompletableFuture()
        )
        .map(ProcessInstanceEvent::getProcessInstanceKey)
        .map(String::valueOf);
    }
}
