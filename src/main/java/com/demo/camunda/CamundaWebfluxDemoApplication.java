package com.demo.camunda;

import io.camunda.zeebe.spring.client.annotation.Deployment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
@Deployment(resources = "classpath*:bpmn/*.bpmn")
public class CamundaWebfluxDemoApplication {

    private static final List<String> ZEEBE_CONNECTION_ERRORS = List.of(
        "Connection refused",
        "UNAVAILABLE",
        "AnnotatedConnectException"
    );

    public static void main(String[] args) {
        printHeader();
        try {
            SpringApplication.run(CamundaWebfluxDemoApplication.class, args);
            printSuccessMessage();
        } catch (Exception e) {
            handleStartupError(e);
        }
    }

    private static void printHeader() {
        System.out.println("\n----------------------");
        System.out.println("CAMUNDA 8 (ZEEBE) + SPRING WEBFLUX");
    }

    private static void printSuccessMessage() {
        System.out.println("\n----------------------");
        System.out.println("Aplicação iniciada com sucesso!");
    }

    private static void handleStartupError(Exception e) {
        Throwable rootCause = findRootCause(e);
        String message = rootCause.getMessage();

        if (isZeebeConnectionError(message)) {
            System.out.println("\n----------------------");
            System.err.println("O sistema não conseguiu conectar no CAMUNDA ZEEBE (Porta 26500).");
        } else {
            e.printStackTrace();
        }
    }

    private static boolean isZeebeConnectionError(String message) {
        if (message == null) {
            return false;
        }

        return ZEEBE_CONNECTION_ERRORS.stream()
            .anyMatch(message::contains);
    }

    private static Throwable findRootCause(Throwable throwable) {
        Throwable rootCause = throwable;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        return rootCause;
    }
}
