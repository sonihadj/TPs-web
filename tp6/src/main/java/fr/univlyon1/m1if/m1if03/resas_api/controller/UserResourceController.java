package fr.univlyon1.m1if.m1if03.resas_api.controller;

import fr.univlyon1.m1if.m1if03.resas_api.dto.UsersResponseDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.jwt.*;
import fr.univlyon1.m1if.m1if03.resas_api.model.User;

import fr.univlyon1.m1if.m1if03.resas_api.service.jwt.UserResourceService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.server.ResponseStatusException;

import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.net.URI;

/**
 * Aiguillage des requêtes liées aux ressources des utilisateurs.
 */
@RestController
@RequestMapping("/users")
public class UserResourceController {

    @Autowired
    private UserResourceService userResourceService;

    @GetMapping(produces = {"application/json", "application/xml"})
    public ResponseEntity<UsersResponseDto> getAllUsers() {
        return ResponseEntity.ok(userResourceService.getAllUsersDto());
    }

    @PostMapping(consumes = {"application/json", "application/xml", "application/x-www-form-urlencoded"})
    public ResponseEntity<Void> createUser(@RequestBody User user) {
        try {
            return ResponseEntity.created(userResourceService.createUser(user)).build();
        } catch (NameAlreadyBoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un utilisateur avec le login " + user.getLogin() + " existe déjà."
            );
        }
    }

    @GetMapping(value = "/{userId}", produces = {"application/json", "application/xml"})
    public ResponseEntity<UserResponseDto> getUserDto(@PathVariable String userId) {
        try {
            //TODO renvoyer qqch de plus complet que juste une instance de la classe User
            return ResponseEntity.ok(userResourceService.getUserDto(userId));
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Utilisateur " + userId + " inconnu."
            );
        }
    }

    @PutMapping(value = "/{userId}", consumes = {"application/json", "application/xml"})
    public ResponseEntity<Void> updateUser(
            @PathVariable String userId,
            @RequestBody UpdateUserRequestDto userMAJ,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            // Appel au service pour la mise à jour de l'utilisateur
            userResourceService.updateUser(userId, userMAJ, request, response);
            return ResponseEntity.noContent().build(); // Mise à jour réussie 204
        } catch (NameNotFoundException e) {
            // Utilisateur non trouvé => creé
            return ResponseEntity.noContent().build(); //code 201
        } catch (IllegalArgumentException e) {
            // Données invalides fournies pour la mise à jour
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Les données fournies pour la mise à jour sont invalides."
            );
        } catch (ResponseStatusException e) {
            // Capture explicite des statuts comme 403 ou autres
            throw e;
        } catch (Exception e) {
            // Gestion des erreurs non prévues
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Une erreur inattendue est survenue : " + e.getMessage()
            );
        }
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        try {
            userResourceService.deleteUser(userId);
            return ResponseEntity.noContent().build();
        } catch (NameNotFoundException ignored) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Impossible de supprimer une login qui n'existe pas");
        }
    }

    @GetMapping(value = "/{userId}/name", produces = {"application/json", "application/xml"})
    public ResponseEntity<NamePropertyUserResponseDto> getUserName(@PathVariable String userId) {
        try {
            return ResponseEntity.ok(userResourceService.getUserName(userId));
        } catch (NameNotFoundException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Utilisateur " + userId + " inconnu."
            );
        }
    }

    @GetMapping(value = "/{userId}/ownedReservations", produces = {"application/json", "application/xml"})
    public ResponseEntity<OwnedReservationsPropertyUserResponseDto> getUserOwnedReservationsDto(@PathVariable String userId) throws NameNotFoundException {
        return ResponseEntity.ok(userResourceService.getReservationsOwnedByUser(userId));
    }

    @GetMapping("/{userId}/ownedReservations/{reservationIndex}/**")
    public ResponseEntity<Void> getUserOwnedReservationsSubProperty(@PathVariable String userId,
                                                                    @PathVariable int reservationIndex,
                                                                    HttpServletRequest request) {
        try {
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header("Link", "reservations/" + userResourceService.getReservationOwnedByUserSubProperty(userId, reservationIndex, request))
                    .build();
        } catch (IndexOutOfBoundsException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "L'utilisateur " + userId + " n'a actuellement pas de réservation avec le numéro " + reservationIndex + "."
            );
        }
    }

    @GetMapping(value = "/{userId}/registeredReservations", produces = {"application/json", "application/xml"})
    public ResponseEntity<RegisteredReservationsPropertyUserResponseDto> getUserRegisteredReservations(@PathVariable String userId, HttpServletRequest request) {
        try {
            // Si l'utilisateur est authentifié et autorisé, procéder à la récupération des réservations
            RegisteredReservationsPropertyUserResponseDto responseDto = userResourceService.getReservationsPlayedByUser(userId, request);
            return ResponseEntity.ok(responseDto);
        } catch (ResponseStatusException e) {
            // Si l'exception de statut est levée (par exemple 403), elle sera automatiquement gérée par le GlobalExceptionHandler
            throw e;
        }
    }

    @GetMapping("/{userId}/registeredReservations/{reservationIndex}/**")
    public ResponseEntity<Void> getUserRegisteredReservationsSubProperty(@PathVariable String userId,
                                                                         @PathVariable int reservationIndex,
                                                                         HttpServletRequest request) {
        try {
            return ResponseEntity
                    .status(HttpStatus.FOUND)
                    .header("Link", "reservations/" + userResourceService.getReservationPlayedByUserSubProperty(userId, reservationIndex, request))
                    .build();
        } catch (IndexOutOfBoundsException e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "L'utilisateur " + userId + " n'a actuellement pas d'inscription à une réservation avec le numéro " + reservationIndex + "."
            );
        }
    }
}
