package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * NotifyWorker - Envia notificações
 */
@Component
public class NotifyWorker {

    @JobWorker(type = "notify", autoComplete = true)
    public Map<String, Object> notify(
            final ActivatedJob job,
            @Variable String caseId,
            @Variable String statusHandled,
            @Variable String customerTier) {
        System.out.println("----------------------");        
        System.out.println("[ZEEBE-WORKER] [4] Enviar Notificações| time=" + java.time.LocalDateTime.now()); 
        System.out.println("Case ID: " + caseId);
        System.out.println("Status: " + statusHandled);
        System.out.println("Customer Tier: " + customerTier);
        System.out.println("Thread: " + Thread.currentThread().getName());
        System.out.println("Enviando notificações:");
        
        Map<String, Object> result = new HashMap<>();
        
        String tier = customerTier != null ? customerTier.toUpperCase() : "BRONZE";
        
        if ("GOLD".equals(tier)) {
            System.out.println("SMS enviado para cliente GOLD");
            System.out.println("Email prioritário enviado para cliente GOLD");
            System.out.println("Ligação agendada em 5 minutos para cliente GOLD");
            result.put("notificationChannels", "SMS,EMAIL,PHONE");
        } else if ("SILVER".equals(tier)) {
            System.out.println("Email enviado para cliente SILVER");
            System.out.println("Push notification enviada para cliente SILVER");
            result.put("notificationChannels", "EMAIL,PUSH");
        } else {
            System.out.println("Email enviado para cliente "+customerTier);
            result.put("notificationChannels", "EMAIL");
        }
        
        result.put("notificationSent", true);
        result.put("notificationTimestamp", System.currentTimeMillis());
        
        System.out.println("Notificações enviadas com sucesso!");
        
        return result;
    }
}
