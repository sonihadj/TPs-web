package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

public final class HrefDto {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "href", isAttribute  = true)
    private final String href;

    public HrefDto(String linkId) {
        this.href = linkId;
    }

    public String getLink() {
        return href;
    }
}