package fr.univlyon1.m1if.m1if03.resas_api.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;

/**
 * DTO représentant un utilisateur et ses réservations.
 */
@JacksonXmlRootElement(localName = "user")
public record ReservationsResponseDto(
        @JacksonXmlElementWrapper(localName = "reservations")
        @JacksonXmlProperty(localName = "reservation")
        List<LinkDto> reservations) {

    /**
     * Méthode utilitaire pour créer une instance de UserResponseDto3 à partir des données.
     */
    public static ReservationsResponseDto of(List<String> reservationIds) {
        // les réservations en utilisant LinkDto
        List<LinkDto> links = reservationIds.stream()
                .map(id -> {
                    String temp = "reservations/" + id; // Concaténer l'ID avec "reservations/"
                    return new LinkDto(temp);           // Créer un LinkDto avec la chaîne concaténée
                })
                .toList();

        return new ReservationsResponseDto(links);
    }

}

