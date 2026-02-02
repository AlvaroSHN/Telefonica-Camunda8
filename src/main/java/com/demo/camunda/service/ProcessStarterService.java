package com.demo.camunda.service;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ProcessInstanceEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * ProcessStarterService - Serviço para iniciar processos no Zeebe
 * 
 * ╔══════════════════════════════════════════════════════════════════════════╗
 * ║  CAMUNDA 8 (Zeebe) - TOTALMENTE ASSÍNCRONO!                              ║
 * ║                                                                          ║
 * ║  DIFERENÇA CRUCIAL vs Camunda 7:                                         ║
 * ║  - Camunda 7: JDBC bloqueante → precisava de boundedElastic()           ║
 * ║  - Camunda 8: gRPC assíncrono → NÃO precisa de boundedElastic()!        ║
 * ║                                                                          ║
 * ║  O ZeebeClient já retorna CompletableFuture que convertemos para Mono.  ║
 * ║  Isso é 100% compatível com Spring WebFlux e Netty!                     ║
 * ╚══════════════════════════════════════════════════════════════════════════╝
 */
@Service
public class ProcessStarterService {

    private final ZeebeClient zeebeClient;

    public ProcessStarterService(ZeebeClient zeebeClient) {
        this.zeebeClient = zeebeClient;
    }

    /**
     * Inicia um processo no Zeebe de forma assíncrona
     * 
     * @param processId ID do processo BPMN (bpmnProcessId)
     * @param variables Variáveis a serem passadas para o processo
     * @return Mono<String> com o ID da instância do processo
     */
    public Mono<String> startProcess(String processId, Map<String, Object> variables) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  [ZEEBE] PROCESS STARTER SERVICE                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("   🧵 Thread ATUAL: " + Thread.currentThread().getName());
        System.out.println("   📋 Process ID: " + processId);
        System.out.println("   📦 Variáveis: " + variables.keySet());
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════╗");
        System.out.println("   ║  ✨ NOTA IMPORTANTE:                                   ║");
        System.out.println("   ║  Com Zeebe, NÃO precisamos mais de boundedElastic()!  ║");
        System.out.println("   ║  O ZeebeClient usa gRPC que é assíncrono por natureza.║");
        System.out.println("   ╚════════════════════════════════════════════════════════╝");
        
        // Converter CompletableFuture para Mono (integração reativa nativa)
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
        .map(key -> {
            System.out.println("\n   ✅ Processo iniciado com sucesso!");
            System.out.println("   🎯 Process Instance Key: " + key);
            System.out.println("   🧵 Thread após resposta: " + Thread.currentThread().getName());
            return String.valueOf(key);
        })
        .doOnError(error -> {
            System.out.println("\n   ❌ Erro ao iniciar processo: " + error.getMessage());
        });
    }

    /**
     * Versão com Business Key para correlação
     */
    public Mono<String> startProcessWithBusinessKey(String processId, String businessKey, Map<String, Object> variables) {
        System.out.println("   🔑 Iniciando processo com Business Key: " + businessKey);
        
        // Adicionar businessKey como variável (Zeebe não tem businessKey nativo como Camunda 7)
        variables.put("businessKey", businessKey);
        
        return startProcess(processId, variables);
    }

    /**
     * Inicia um processo com uma mensagem (para processos que começam com Message Start Event)
     */
    public Mono<String> startProcessWithMessage(String messageName, String correlationKey, Map<String, Object> variables) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  [ZEEBE] START PROCESS WITH MESSAGE                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("   📨 Message Name: " + messageName);
        System.out.println("   🔑 Correlation Key: " + correlationKey);
        
        return Mono.fromFuture(() ->
            zeebeClient
                .newPublishMessageCommand()
                .messageName(messageName)
                .correlationKey(correlationKey)
                .variables(variables)
                .send()
                .toCompletableFuture()
        )
        .map(response -> {
            System.out.println("   ✅ Mensagem publicada com sucesso!");
            return String.valueOf(response.getMessageKey());
        });
    }

    /**
     * Cancela uma instância de processo
     */
    public Mono<Void> cancelProcess(long processInstanceKey) {
        System.out.println("\n   🛑 Cancelando processo: " + processInstanceKey);
        
        return Mono.fromFuture(() ->
            zeebeClient
                .newCancelInstanceCommand(processInstanceKey)
                .send()
                .toCompletableFuture()
        ).then();
    }
}
