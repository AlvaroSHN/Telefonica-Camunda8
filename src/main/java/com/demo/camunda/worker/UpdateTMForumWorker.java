package com.demo.camunda.worker;

import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import io.camunda.zeebe.spring.client.annotation.Variable;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * UpdateTMForumWorker - Atualiza o TroubleTicket no formato TMForum
 */
@Component
public class UpdateTMForumWorker {

    @JobWorker(type = "update-tmforum", autoComplete = true)
    public Map<String, Object> updateTMForum(
            final ActivatedJob job,
            @Variable String troubleTicketId,
            @Variable String caseId,
            @Variable String currentStatus,
            @Variable String severity,
            @Variable(name = "slaName") String slaName) {
        
        System.out.println("\n   ╔════════════════════════════════════════════════════════════╗");
        System.out.println("   ║  [ZEEBE WORKER 5] UPDATE TMFORUM TROUBLETICKET             ║");
        System.out.println("   ╚════════════════════════════════════════════════════════════╝");
        
        System.out.println("   📋 TroubleTicket ID: " + troubleTicketId);
        System.out.println("   🔗 External ID (Case): " + caseId);
        System.out.println("   🧵 Thread: " + Thread.currentThread().getName());
        
        System.out.println("\n   📝 Atualizando TroubleTicket TMForum:");
        System.out.println("      • status: " + currentStatus);
        System.out.println("      • severity: " + severity);
        System.out.println("      • slaName: " + slaName);
        System.out.println("      • lastUpdate: " + OffsetDateTime.now());
        
        // Simular construção do payload TMForum
        StringBuilder tmforumPayload = new StringBuilder();
        tmforumPayload.append("{\n");
        tmforumPayload.append("  \"@type\": \"TroubleTicket\",\n");
        tmforumPayload.append("  \"id\": \"").append(troubleTicketId).append("\",\n");
        tmforumPayload.append("  \"externalId\": \"").append(caseId).append("\",\n");
        tmforumPayload.append("  \"status\": \"").append(currentStatus).append("\",\n");
        tmforumPayload.append("  \"severity\": \"").append(severity).append("\",\n");
        tmforumPayload.append("  \"lastUpdate\": \"").append(OffsetDateTime.now()).append("\"\n");
        tmforumPayload.append("}");
        
        System.out.println("\n   📤 Payload TMForum (TMF621):");
        System.out.println("   " + tmforumPayload.toString().replace("\n", "\n   "));
        
        System.out.println("\n   🌐 [SIMULAÇÃO] Chamando API TMForum: PATCH /troubleTicket/" + troubleTicketId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("tmforumUpdated", true);
        result.put("tmforumUpdateTimestamp", System.currentTimeMillis());
        
        System.out.println("   ✅ TroubleTicket atualizado no TMForum!");
        
        return result;
    }
}
