package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.dto.*;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.service.jwt.ReservationResourceService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.net.URI;

/**
 * Contrôleur REST pour gérer les ressources de réservation.
 */
@RestController
@RequestMapping("/reservations")
public class ReservationResourceController {

    @Autowired
    private ReservationResourceService reservationResourceService;

    /**
     * Récupère toutes les réservations sous forme de liens.
     *
     * @return Une réponse contenant la liste des réservations.
     */

    @GetMapping
    public ResponseEntity<ReservationsResponseDto> getAllReservationsDto() {
        ReservationsResponseDto reservations = reservationResourceService.getAllReservationsDto();
        return ResponseEntity.ok(reservations);
    }

    /**
     * Crée une nouvelle réservation.
     *
     * @param Reservation Les détails de la réservation.
     * @return Une réponse contenant l'URI de la nouvelle réservation.
     */
    @PostMapping
    public ResponseEntity<Void> createReservation(@RequestBody ReservationRequestDto Reservation, HttpServletRequest request, HttpServletResponse response) {
        try {
            // Appeler le service pour créer la réservation
            URI location = reservationResourceService.createReservationDto(Reservation, request, response);
            return ResponseEntity.created(location).build(); // 201 Réservation créée
        } catch (IllegalArgumentException e) {
            // Exception pour des paramètres non valides
            return ResponseEntity.badRequest().build(); // 400 Paramètres non acceptables
        }
    }

    /**
     * Récupère les détails d'une réservation spécifique.
     *
     * @param reservationId L'ID de la réservation.
     * @return Une réponse contenant les détails de la réservation.
     */
    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponseDto> getReservation(@PathVariable int reservationId) {
        try {
            // Récupérer la réservation
            ReservationResponseDto reservation = reservationResourceService.getReservation(reservationId);
            return ResponseEntity.ok(reservation); // 200 Réservation trouvée

        } catch (InvalidNameException | NameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Réservation non trouvée
        } catch (DeletedReservationException e) {
            return ResponseEntity.status(HttpStatus.GONE).build(); // 410 La réservation a existé mais a été supprimée
        }
    }

    /**
     * Met à jour une réservation spécifique.
     *
     * @param reservationId L'ID de la réservation.
     * @param reservation Les détails mis à jour de la réservation.
     * @return Une réponse vide avec un code 204 en cas de succès.
     */
    @PutMapping("/{reservationId}")
    public ResponseEntity<Void> updateReservation(@PathVariable int reservationId, @RequestBody ReservationRequestDto reservation, HttpServletRequest request) {
        try {
            // Mettre à jour la réservation
            reservationResourceService.updateReservation(reservationId, reservation, request);
            return ResponseEntity.noContent().build(); // 204 Réservation correctement mise à jour

        } catch (InvalidNameException e) {
            return ResponseEntity.badRequest().build(); // 400 Paramètres de la requête non acceptables
        } /*catch (NameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Réservation non trouvée
        }*/ catch (NameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supprime une réservation spécifique.
     *
     * @param id L'ID de la réservation.
     * @return Une réponse vide avec un code 204 en cas de succès.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable int id, HttpServletRequest request, HttpServletResponse response) {
        try {
            reservationResourceService.deleteReservation(id, request, response);
            return ResponseEntity.noContent().build();
        } catch (InvalidNameException | NameNotFoundException | DeletedReservationException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère les joueurs inscrits à une réservation spécifique.
     *
     * @param reservationId L'ID de la réservation.
     * @return Une réponse contenant la liste des joueurs.
     */
    @GetMapping("/{reservationId}/players")
    public ResponseEntity<UsersResponseDto2> getPlayersByReservationId(@PathVariable int reservationId) {
        try {
            // Appel au service pour récupérer les joueurs de la réservation.
            UsersResponseDto2 players = reservationResourceService.findPlayersByReservationIdUserResponseDto(reservationId);
            return ResponseEntity.ok(players); // Retourne 200 OK avec la liste des joueurs.
        } catch (NameNotFoundException | InvalidNameException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // Retourne 404 Not Found.
        } catch (DeletedReservationException e) {
            return ResponseEntity.status(HttpStatus.GONE).build(); // Retourne 410 Gone.
        }
    }



    /**
     * Redirige vers la sous-ressource correspondante de la collection d'utilisateurs.
     *
     * @param reservationId L'ID de la réservation.
     * @param request        La requête HTTP initiale.
     * @return Une réponse de redirection HTTP.
     */
    @GetMapping(value = "/{reservationId}/players/**")
    public ResponseEntity<Void> propertyPlayers(
            @PathVariable int reservationId,
            HttpServletRequest request) {
        try {
            // Extraction du chemin "users/*" à partir de l'URL originale
            String requestURI = request.getRequestURI(); // Exemple : "/reservations/{reservationId}/players/somePlayerId"
            String userPath = requestURI.substring(requestURI.indexOf("/players/") + "/players/".length()); // Exemple : "somePlayerId"

            // Construction de l'URL cible
            String redirectUrl = "/users/" + userPath;

            // Redirection vers le nouvel endpoint
            return ResponseEntity.status(HttpStatus.FOUND) // HTTP 302 Redirection
                    .header("Link", String.valueOf(URI.create(redirectUrl)))
                    .build();
        } catch (DeletedReservationException e) {
            return ResponseEntity.status(HttpStatus.GONE).build(); // Retourne 410 Gone
        }
    }


}
