package fr.univlyon1.m1if.m1if03.resas_api.dto.jwt;

import fr.univlyon1.m1if.m1if03.resas_api.dto.LinkDto;

import java.util.List;

/**
 * DTO pour représenter les réservations auxquelles un utilisateur est inscrit.
 */
public class RegisteredReservationsPropertyUserResponseDto {
    private List<LinkDto> registeredReservations;

    public RegisteredReservationsPropertyUserResponseDto(List<LinkDto> registeredReservations) {
        this.registeredReservations = registeredReservations;
    }

    public List<LinkDto> getRegisteredReservations() {
        return registeredReservations;
    }

    public void setRegisteredReservations(List<LinkDto> registeredReservations) {
        this.registeredReservations = registeredReservations;
    }
}
