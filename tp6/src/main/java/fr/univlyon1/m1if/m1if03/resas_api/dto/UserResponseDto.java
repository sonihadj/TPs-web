package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/**
 * DTO représentant un utilisateur et ses réservations.
 */
@JacksonXmlRootElement(localName = "user")
public record UserResponseDto(
        String login,
        String name,
        @JacksonXmlElementWrapper(localName = "ownedReservations")
        @JacksonXmlProperty(localName = "reservation")
        List<String> ownedReservations) {

        // Méthode utilitaire pour créer une instance de UserResponseDto3 à partir des données
        public static UserResponseDto of(String login, String name, List<String> reservationIds) {
                return new UserResponseDto(
                        login,
                        name,
                        reservationIds.stream()
                                .map(id -> "reservations/" + id)  // Formate chaque ID comme "reservations/{id}"
                                .peek(formattedId -> System.out.println("Formatted ID: " + formattedId)) // Log chaque ID formaté
                                .toList()
                );
        }
}
