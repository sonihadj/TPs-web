package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import java.util.List;

/**
 * DTO représentant les réservations d'un utilisateur.
 * Ce DTO sera utilisé pour les réponses au format JSON et XML.
 */
@JacksonXmlRootElement(localName = "ownedReservations")
public record OwnedReservationDto(
        @JsonProperty("ownedReservations") // JSON
        @JacksonXmlElementWrapper(localName = "ownedReservations") // XML
        @JacksonXmlProperty(localName = "reservation") // XML
        List<String> ownedReservations) {

        // Méthode utilitaire pour créer une instance de OwnedReservationDto à partir d'une liste de réservations
        public static OwnedReservationDto of(List<String> reservations) {
                return new OwnedReservationDto(
                        reservations.stream()
                                .map(id -> "reservations/" + id)  // Formate chaque ID comme "reservations/{id}"
                                .peek(formattedId -> System.out.println("Formatted ID: " + formattedId)) // Log chaque ID formaté
                                .toList()
                );
        }
}
