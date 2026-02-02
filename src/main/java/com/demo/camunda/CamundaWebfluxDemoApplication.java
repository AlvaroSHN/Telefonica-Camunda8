package com.demo.camunda;

import io.camunda.zeebe.spring.client.annotation.Deployment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CamundaWebfluxDemoApplication - Aplicação principal
 * 
 * ╔══════════════════════════════════════════════════════════════════════════╗
 * ║  CAMUNDA 8 (ZEEBE) + SPRING WEBFLUX                                      ║
 * ║                                                                          ║
 * ║  Esta aplicação demonstra a integração entre:                            ║
 * ║  - Spring WebFlux (Reactive/Netty)                                       ║
 * ║  - Camunda 8 / Zeebe (gRPC assíncrono)                                   ║
 * ║  - TMForum TroubleTicket (TMF621)                                        ║
 * ║                                                                          ║
 * ║  DIFERENÇA vs Camunda 7:                                                 ║
 * ║  - Camunda 7: JDBC bloqueante → incompatível com WebFlux                ║
 * ║  - Camunda 8: gRPC assíncrono → 100% compatível com WebFlux!            ║
 * ╚══════════════════════════════════════════════════════════════════════════╝
 * 
 * @Deployment: Faz o deploy automático dos processos BPMN no Zeebe
 */
@SpringBootApplication
@Deployment(resources = "classpath*:bpmn/*.bpmn")
public class CamundaWebfluxDemoApplication {

    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                                          ║");
        System.out.println("║   CAMUNDA 8 (ZEEBE) + SPRING WEBFLUX DEMO                               ║");
        System.out.println("║                                                                          ║");
        System.out.println("║   ✅ Zeebe usa gRPC (assíncrono) - NÃO bloqueia o Netty!               ║");
        System.out.println("║   ✅ Workers são executados de forma não-bloqueante                     ║");
        System.out.println("║   ✅ Integração nativa com Project Reactor (Mono/Flux)                  ║");
        System.out.println("║                                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════════╝");
        System.out.println("\n");
        
        SpringApplication.run(CamundaWebfluxDemoApplication.class, args);
        
        System.out.println("\n✅ Aplicação iniciada com sucesso!");
        System.out.println("🚀 API de Simulação: http://localhost:8080/api/simulate");
        System.out.println("📋 Certifique-se de que o Zeebe está rodando em localhost:26500");
        System.out.println("   Para iniciar Zeebe com Docker:");
        System.out.println("   docker run -p 26500:26500 camunda/zeebe:latest");
    }
}
