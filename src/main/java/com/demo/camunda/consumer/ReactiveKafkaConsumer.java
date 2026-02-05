package com.demo.camunda.consumer;


import com.demo.camunda.dispatcher.EventDispatcher;
import com.demo.camunda.model.CaseUpdateEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;


@Component
public class ReactiveKafkaConsumer implements CommandLineRunner {

    private final EventDispatcher eventDispatcher;
    private final ObjectMapper objectMapper;

    public ReactiveKafkaConsumer(EventDispatcher eventDispatcher) {
        this.eventDispatcher = eventDispatcher;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Este método roda AUTOMATICAMENTE assim que o Spring sobe.
     */
    @Override
    public void run(String... args) {
        // 1. Configurações do Consumidor Kafka
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.CLIENT_ID_CONFIG, "camunda-consumer-client");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "camunda-demo-group"); 
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"); 

        // 2. Define qual tópico escutar
        ReceiverOptions<String, String> receiverOptions = ReceiverOptions.<String, String>create(props)
                .subscription(Collections.singleton("case-updates"));

        // 3. Inicia o fluxo Reativo
        System.out.println("\n----------------------"); 
        System.out.println("[KAFKA] Iniciando Listener Reativo no tópico 'case-updates' "+ java.time.LocalDateTime.now());
        
        KafkaReceiver.create(receiverOptions)
                .receive()
                .flatMap(record -> {
                    return processMessage(record.value())
                            // Garante que confirma a leitura mesmo se o processamento ignorou a msg
                            .doFinally(signal -> record.receiverOffset().acknowledge()); 
                })
                .subscribe(
                        null, 
                        error -> System.err.println(" Erro fatal no Consumer Kafka: " + error.getMessage())
                );
    }

public Mono<String> processMessage(String jsonMessage) {
        System.out.println("\n----------------------"); 
        System.out.println("KAFKA CONSUMER - MENSAGEM RECEBIDA  consumer.ReactiveKafkaConsumer.processMessage");
        System.out.println("JSON Bruto: " + jsonMessage);
        
        return Mono.fromCallable(() -> {
                    System.out.println("   [1.1]  Deserializando...");
                    return objectMapper.readValue(jsonMessage, CaseUpdateEvent.class);
                })
                .flatMap(event -> {
                    System.out.println("   [1.2]  Enviando para Dispatcher...");
                    return eventDispatcher.dispatch(event);
                })
                .doOnSuccess(processId -> {
                    System.out.println("   [1.3]  Sucesso! PID: " + processId);
                })
                // --- AQUI ESTÁ A PROTEÇÃO ---
                .onErrorResume(e -> {
                    System.err.println("     ERRO TRATADO (O Consumer continua vivo!)");
                    System.err.println("     Motivo: " + e.getMessage());
                    // Retorna vazio para o fluxo continuar processando as próximas msgs
                    return Mono.empty(); 
                });
    }

    // Mantido para compatibilidade
    public Mono<String> processEvent(CaseUpdateEvent event) {
        System.out.println("\n----------------------");
        System.out.println("ReactiveKafkaConsumer.processEvent -->" +event);
        return eventDispatcher.dispatch(event);
    }
}