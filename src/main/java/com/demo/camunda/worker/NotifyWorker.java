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
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 4] NOTIFY                                   ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 Case ID: " + caseId);
        System.out.println("   🔄 Status: " + statusHandled);
        System.out.println("   👤 Customer Tier: " + customerTier);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   📧 Enviando notificações:");
        
        Map<String, Object> result = new HashMap<>();
        
        String tier = customerTier != null ? customerTier.toUpperCase() : "BRONZE";
        
        if ("GOLD".equals(tier)) {
            System.out.println("      📱 SMS enviado para cliente GOLD");
            System.out.println("      📧 Email prioritário enviado");
            System.out.println("      📞 Ligação agendada em 5 minutos");
            result.put("notificationChannels", "SMS,EMAIL,PHONE");
        } else if ("SILVER".equals(tier)) {
            System.out.println("      📧 Email enviado");
            System.out.println("      📱 Push notification enviada");
            result.put("notificationChannels", "EMAIL,PUSH");
        } else {
            System.out.println("      📧 Email enviado");
            result.put("notificationChannels", "EMAIL");
        }
        
        result.put("notificationSent", true);
        result.put("notificationTimestamp", System.currentTimeMillis());
        
        System.out.println("   ✅ Notificações enviadas com sucesso!");
        
        return result;
    }
}
