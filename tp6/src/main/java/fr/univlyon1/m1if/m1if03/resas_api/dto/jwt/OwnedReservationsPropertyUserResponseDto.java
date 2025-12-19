package fr.univlyon1.m1if.m1if03.resas_api.dto.jwt;

import fr.univlyon1.m1if.m1if03.resas_api.dto.LinkDto;

import java.util.List;

/**
 * DTO pour représenter les réservations possédées par un utilisateur.
 */
public class OwnedReservationsPropertyUserResponseDto {
    private List<LinkDto> ownedReservations;

    public OwnedReservationsPropertyUserResponseDto(List<LinkDto> ownedReservations) {
        this.ownedReservations = ownedReservations;
    }

    public List<LinkDto> getOwnedReservations() {
        return ownedReservations;
    }

    public void setOwnedReservations(List<LinkDto> ownedReservations) {
        this.ownedReservations = ownedReservations;
    }
}
