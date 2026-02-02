package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * TMForum RelatedParty - Representa uma parte relacionada ao ticket
 * (cliente, responsável, equipe, etc.)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RelatedParty {
    
    private String id;
    private String href;
    private String name;
    private String role; // "customer", "assignee", "reporter", etc.
    private String referredType; // "Individual", "Organization"
    
    public RelatedParty() {}
    
    public RelatedParty(String id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getReferredType() { return referredType; }
    public void setReferredType(String referredType) { this.referredType = referredType; }
}
