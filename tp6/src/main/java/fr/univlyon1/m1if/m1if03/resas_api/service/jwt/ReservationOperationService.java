package fr.univlyon1.m1if.m1if03.resas_api.service.jwt;

import fr.univlyon1.m1if.m1if03.resas_api.dto.CommentRequestDto;
import fr.univlyon1.m1if.m1if03.resas_api.exception.EnPlus.ReservationNotFoundException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.EnPlus.UserNotAuthenticatedException;
import fr.univlyon1.m1if.m1if03.resas_api.model.Comment;
import fr.univlyon1.m1if.m1if03.resas_api.model.Reservation;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.exception.CompleteReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerAlreadyRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.exception.PlayerNotRegisteredException;
import fr.univlyon1.m1if.m1if03.resas_api.connection.IJwtConnectionManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;

/**
 * Méthodes de service pour les opérations métier sur les réservations avec JWT.
 */
@Service
public class ReservationOperationService {

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private IJwtConnectionManager jwtConnectionManager;

    /**
     * Inscrit un utilisateur à une réservation.
     */
    public void registerUserToReservation(int reservationId, HttpServletRequest request) throws
            InvalidNameException, NameNotFoundException, CompleteReservationException, PlayerAlreadyRegisteredException, DeletedReservationException {
        // Récupération de la réservation
        Reservation reservation = reservationDao.findOne(reservationId);

        // Vérification si la réservation est complète
        if (reservation.isCompleted()) {
            throw new CompleteReservationException("La réservation " + reservationId + " est déjà complète.");
        }

        // Récupération de l'utilisateur à partir du token JWT
        String userId = jwtConnectionManager.getUser(request);

        // Ajout de l'utilisateur à la réservation
        if (!reservation.addPlayer(userId)) {
            throw new PlayerAlreadyRegisteredException("Vous êtes déjà inscrit.e à la réservation " + reservationId + ".");
        }
    }

    /**
     * Désinscrit un utilisateur d'une réservation.
     */
    public void unregisterUserFromReservation(int reservationId, HttpServletRequest request) throws
            InvalidNameException, NameNotFoundException, PlayerNotRegisteredException, DeletedReservationException,
            ReservationNotFoundException, UserNotAuthenticatedException {

        // Récupération de la réservation
        Reservation reservation = reservationDao.findOne(reservationId); // ce findOne peut throw DeletedReservationException
        if (reservation == null) {
            throw new ReservationNotFoundException("Réservation " + reservationId + " introuvable.");
        }

        // Récupération de l'utilisateur à partir du token JWT
        String userId = jwtConnectionManager.getUser(request);
        if (userId == null) {
            throw new UserNotAuthenticatedException("Utilisateur non authentifié.");
        }

        // Suppression de l'utilisateur de la réservation
        if (!reservation.removePlayer(userId)) {
            throw new PlayerNotRegisteredException("Utilisateur non inscrit dans la réservation " + reservationId + ".");
        }
    }


    /**
     * Ajoute un commentaire à une réservation.
     */
    public void addComment(int reservationId, CommentRequestDto commentDto, HttpServletRequest request) throws
            InvalidNameException, NameNotFoundException, DeletedReservationException {
        // Récupération de la réservation
        Reservation reservation = reservationDao.findOne(reservationId);

        // Récupération de l'utilisateur à partir du token JWT
        String userId = jwtConnectionManager.getUser(request);

        // Création du commentaire et ajout à la réservation
        Comment comment = new Comment(userId, commentDto.content());
        reservation.addComment(comment);
    }
}
