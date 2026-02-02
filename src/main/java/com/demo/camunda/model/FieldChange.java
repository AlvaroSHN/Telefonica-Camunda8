package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * FieldChange - Representa a alteração de um campo específico
 * 
 * Contém o valor antigo e o novo valor, permitindo que o
 * EventDispatcher tome decisões baseadas na transição.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldChange {
    
    /** Valor antes da alteração */
    private String oldValue;
    
    /** Valor após a alteração */
    private String newValue;
    
    public FieldChange() {}
    
    public FieldChange(String oldValue, String newValue) {
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    @Override
    public String toString() {
        return "FieldChange{" +
                "oldValue='" + oldValue + '\'' +
                " -> newValue='" + newValue + '\'' +
                '}';
    }
}
