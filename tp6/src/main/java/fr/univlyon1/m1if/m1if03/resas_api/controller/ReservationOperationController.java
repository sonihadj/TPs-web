package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.dto.CommentRequestDto;


import fr.univlyon1.m1if.m1if03.resas_api.exception.CompleteReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.EnPlus.ReservationNotFoundException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.EnPlus.UserNotAuthenticatedException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerAlreadyRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import fr.univlyon1.m1if.m1if03.resas_api.service.jwt.ReservationOperationService;
import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;


@RestController
@RequestMapping("/reservations")
public class ReservationOperationController {


    @Autowired
    private ReservationOperationService reservationOperationService;

    /**
     * Endpoint pour enregistrer un utilisateur à une réservation.
     *
     * @param request       L'objet HttpServletRequest contenant les informations utilisateur.
     * @param reservationId L'identifiant de la réservation.
     * @return ResponseEntity<Void> La réponse HTTP correspondant au résultat de l'opération.
     */
    @PostMapping(value = "/{reservationId}/register", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> registerUserToReservation(HttpServletRequest request, @PathVariable int reservationId) {
        try {
            // Appelle le service pour inscrire l'utilisateur à la réservation
            reservationOperationService.registerUserToReservation(reservationId, request);
            return ResponseEntity.noContent().build(); // Retourne 204 No Content si tout s'est bien passé
        } catch (CompleteReservationException | PlayerAlreadyRegisteredException e) {
            // 422 Unprocessable Entity si la réservation est complète ou l'utilisateur déjà inscrit
            return ResponseEntity.unprocessableEntity().build();
        } catch (NameNotFoundException e) {
            // 404 Not Found si l'utilisateur ou la réservation n'existe pas
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (InvalidNameException e) {
            // 400 Bad Request si le nom est invalide
            return ResponseEntity.badRequest().build();
        } catch (DeletedReservationException e) {
            // 410 Gone si la réservation a été supprimée
            return ResponseEntity.status(HttpStatus.GONE).build();
        }
    }

    /**
     * Endpoint pour désinscrire un utilisateur d'une réservation.
     *
     * @param request       L'objet HttpServletRequest contenant les informations utilisateur.
     * @param reservationId L'identifiant de la réservation.
     * @return ResponseEntity<Void> La réponse HTTP correspondant au résultat de l'opération.
     */
    @DeleteMapping(value = "/{reservationId}/unregister")
    public ResponseEntity<Void> unregisterUserFromReservation(HttpServletRequest request, @PathVariable int reservationId) {
        try {
            // Appelle le service pour désinscrire l'utilisateur de la réservation
            reservationOperationService.unregisterUserFromReservation(reservationId, request);
            return ResponseEntity.noContent().build(); // 204 No Content si tout s'est bien passé
        } catch (InvalidNameException | NameNotFoundException e) {
            // 400 Bad Request pour des erreurs liées à des données invalides
            return ResponseEntity.badRequest().build();
        } catch (PlayerNotRegisteredException e) {
            // 422 Unprocessable Entity si l'utilisateur n'est pas enregistré dans la réservation
            return ResponseEntity.unprocessableEntity().build();
        } catch (DeletedReservationException e) {
            // 410 Gone si la réservation a été supprimée
            return ResponseEntity.status(HttpStatus.GONE).build();
        } catch (ReservationNotFoundException e) {
            // 404 Not Found si la réservation n'existe pas
            return ResponseEntity.notFound().build();
        } catch (UserNotAuthenticatedException e) {
            // 401 Unauthorized si l'utilisateur n'est pas authentifié
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }


    /**
     * Endpoint pour ajouter un commentaire à une réservation.
     *
     * @param comment       Le commentaire à ajouter, représenté par un DTO.
     * @param reservationId L'identifiant de la réservation.
     * @param request       L'objet HttpServletRequest contenant les informations utilisateur.
     * @return ResponseEntity<Void> La réponse HTTP correspondant au résultat de l'opération.
     */
    @PostMapping(value = "/{reservationId}/comment", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> addComment(@RequestBody CommentRequestDto comment, @PathVariable int reservationId, HttpServletRequest request) {
        try {
            // Appelle le service pour ajouter un commentaire à une réservation
            reservationOperationService.addComment(reservationId, comment, request);
            return ResponseEntity.noContent().build(); // Retourne 204 No Content si tout s'est bien passé
        } catch (NameNotFoundException | InvalidNameException e) {
            // 404 Not Found si la réservation ou l'utilisateur est introuvable
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (DeletedReservationException e) {
            // 410 Gone si la réservation a été supprimée
            return ResponseEntity.status(HttpStatus.GONE).build();
        }
    }
}
