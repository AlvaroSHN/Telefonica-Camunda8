package com.demo.camunda.model;

/**
 * Tipos de eventos que podem ocorrer em um CASE
 * 
 * Usado para roteamento de primeiro nível no EventDispatcher
 */
public enum EventType {
    
    /** Novo CASE foi criado */
    CASE_CREATED,
    
    /** Campos do CASE foram atualizados */
    CASE_UPDATED,
    
    /** Status do CASE mudou */
    STATUS_CHANGED,
    
    /** Prioridade/Severidade mudou */
    PRIORITY_CHANGED,
    
    /** CASE foi atribuído a alguém */
    CASE_ASSIGNED,
    
    /** Nota/comentário foi adicionado */
    NOTE_ADDED,
    
    /** Anexo foi adicionado */
    ATTACHMENT_ADDED,
    
    /** CASE foi fechado */
    CASE_CLOSED,
    
    /** CASE foi reaberto */
    CASE_REOPENED,
    
    /** SLA está próximo de expirar */
    SLA_WARNING,
    
    /** SLA foi violado */
    SLA_BREACHED,
    
    /** Escalação automática */
    ESCALATION_TRIGGERED
}
