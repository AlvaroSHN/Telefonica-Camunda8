package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * TMForum RelatedEntity - Representa uma entidade relacionada ao ticket
 * (produto, serviço, recurso, etc.)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RelatedEntity {
    
    private String id;
    private String href;
    private String name;
    private String role; // "affectedService", "affectedResource", etc.
    private String referredType; // "Product", "Service", "Resource"
    
    public RelatedEntity() {}
    
    public RelatedEntity(String id, String name, String role, String referredType) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.referredType = referredType;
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
