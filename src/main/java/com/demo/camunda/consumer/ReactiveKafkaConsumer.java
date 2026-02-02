package com.demo.camunda.consumer;

import com.demo.camunda.dispatcher.EventDispatcher;
import com.demo.camunda.model.CaseUpdateEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * ReactiveKafkaConsumer - Consumidor Reativo de Eventos Kafka
 * 
 * Este componente é o PONTO DE ENTRADA dos eventos no sistema.
 * Ele escuta o tópico Kafka "case-updates" e encaminha para o EventDispatcher.
 * 
 * IMPORTANTE: Em produção, este consumidor seria configurado com reactor-kafka.
 * Para esta demo, simulamos o consumo via método público que pode ser chamado
 * pelo controller de simulação.
 * 
 * O fluxo é 100% reativo e não bloqueia o event loop do Netty!
 */
@Component
public class ReactiveKafkaConsumer {

    private final EventDispatcher eventDispatcher;
    private final ObjectMapper objectMapper;

    public ReactiveKafkaConsumer(EventDispatcher eventDispatcher) {
        this.eventDispatcher = eventDispatcher;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Processa uma mensagem recebida do Kafka
     * 
     * Em produção, este método seria chamado pelo KafkaReceiver:
     * 
     * kafkaReceiver.receive()
     *     .flatMap(record -> processMessage(record.value()))
     *     .subscribe();
     */
    public Mono<String> processMessage(String jsonMessage) {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  [1] KAFKA CONSUMER - MENSAGEM RECEBIDA                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("   📨 Mensagem JSON recebida do tópico 'case-updates'");
        System.out.println("   🧵 Thread atual: " + Thread.currentThread().getName());
        System.out.println("   ⚡ Este é o event loop do Netty - NÃO podemos bloquear aqui!");
        
        return Mono.fromCallable(() -> {
                    System.out.println("\n   [1.1] 📝 Deserializando JSON para CaseUpdateEvent...");
                    CaseUpdateEvent event = objectMapper.readValue(jsonMessage, CaseUpdateEvent.class);
                    System.out.println("   ✅ Evento deserializado com sucesso!");
                    return event;
                })
                .flatMap(event -> {
                    System.out.println("\n   [1.2] 🚀 Encaminhando para o EventDispatcher...");
                    System.out.println("   🧵 Thread atual: " + Thread.currentThread().getName());
                    return eventDispatcher.dispatch(event);
                })
                .doOnSuccess(processId -> {
                    System.out.println("\n   [1.3] ✅ Processamento concluído!");
                    System.out.println("   📋 Process Instance ID: " + processId);
                    System.out.println("   🧵 Thread final: " + Thread.currentThread().getName());
                })
                .doOnError(error -> {
                    System.out.println("\n   ❌ ERRO no processamento: " + error.getMessage());
                    error.printStackTrace();
                });
    }

    /**
     * Processa um evento já deserializado
     */
    public Mono<String> processEvent(CaseUpdateEvent event) {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║  [1] KAFKA CONSUMER - EVENTO RECEBIDO (DIRETO)               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println("   📥 Evento recebido diretamente (sem deserialização)");
        System.out.println("   🧵 Thread atual: " + Thread.currentThread().getName());
        System.out.println("   📋 Case ID: " + event.getCaseId());
        System.out.println("   🏷️  Event Type: " + event.getEventType());
        
        return eventDispatcher.dispatch(event)
                .doOnSuccess(processId -> {
                    System.out.println("\n   ✅ Processamento concluído!");
                    System.out.println("   📋 Process Instance ID: " + processId);
                })
                .doOnError(error -> {
                    System.out.println("\n   ❌ ERRO: " + error.getMessage());
                });
    }
}
