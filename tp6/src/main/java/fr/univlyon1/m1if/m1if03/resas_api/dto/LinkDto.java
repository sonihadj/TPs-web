package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.net.URI;

/**
 * DTO de type Link (voir doc OpenAPI).
 */
public final class LinkDto {
    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "href", isAttribute  = true)
    private final URI link;

    public LinkDto(String linkId) {
        this.link = URI.create(linkId);
    }

    public URI getLink() {
        return link;
    }
}
