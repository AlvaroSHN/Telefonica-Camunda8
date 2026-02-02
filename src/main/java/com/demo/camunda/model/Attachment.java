package com.demo.camunda.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * TMForum Attachment - Representa um anexo no ticket
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Attachment {
    
    private String id;
    private String href;
    private String name;
    private String description;
    private String mimeType;
    private String url;
    private Long size;
    
    public Attachment() {}
    
    public Attachment(String name, String url, String mimeType) {
        this.name = name;
        this.url = url;
        this.mimeType = mimeType;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
}
