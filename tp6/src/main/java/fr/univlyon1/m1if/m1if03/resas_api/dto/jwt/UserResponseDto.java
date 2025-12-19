package fr.univlyon1.m1if.m1if03.resas_api.dto.jwt;

//import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import fr.univlyon1.m1if.m1if03.resas_api.dto.LinkDto;

import java.util.List;

/**
 * DTO représentant la réponse d'un utilisateur (UserResponse).
 * @param login Le login de l'utilisateur.
 * @param name Le nom de l'utilisateur.
 * @param ownedReservations Liste des identifiants de réservations créées par l'utilisateur.
// * @param registeredReservations Liste des identifiants de réservations auxquelles l'utilisateur est inscrit.
 */
@JacksonXmlRootElement(localName = "user")
public record UserResponseDto(
        @JacksonXmlProperty(localName = "login")
        String login,

        @JacksonXmlProperty(localName = "name")
        String name,

        @JacksonXmlElementWrapper(localName = "ownedReservations", useWrapping = true)
        @JacksonXmlProperty(localName = "reservation")
        List<LinkDto> ownedReservations // Liste des liens vers les réservations créées par l'utilisateur

//        @JacksonXmlElementWrapper(localName = "registeredReservations", useWrapping = true)
//        @JacksonXmlProperty(localName = "reservation")
//        List<LinkDto> registeredReservations// Liste des liens vers les réservations auxquelles l'utilisateur est inscrit
) {
}
