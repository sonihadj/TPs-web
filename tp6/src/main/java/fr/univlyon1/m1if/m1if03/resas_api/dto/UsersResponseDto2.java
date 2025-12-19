package fr.univlyon1.m1if.m1if03.resas_api.dto;


import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

//import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de type UserResponse (voir doc OpenAPI).
 * @param players Liste de liens vers les utilisateurs
 */
@JacksonXmlRootElement(localName = "players")
public record UsersResponseDto2(
        @JacksonXmlElementWrapper(useWrapping = false)
        @JacksonXmlProperty(localName = "link")
        @JsonUnwrapped
        List<LinkDto> players) {
    public static UsersResponseDto2 of(List<String> players) {
        return new UsersResponseDto2(
                players.stream()
                        .map(r -> new LinkDto(r))
                        .collect(Collectors.toList())
        );
    }
}
