package fr.univlyon1.m1if.m1if03.resas_api.service.jwt;

import fr.univlyon1.m1if.m1if03.resas_api.connection.IJwtConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.dto.*;
import fr.univlyon1.m1if.m1if03.resas_api.model.Reservation;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.exception.DeletedReservationException;
import fr.univlyon1.m1if.m1if03.resas_api.util.ResasJwtTokenProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Méthodes de service du contrôleur de ressources des réservations avec JWT.
 */
@Service("jwtReservationOperationService") // modif
public class ReservationResourceService {

    @Autowired
    private ReservationDao reservationDao;

    @Autowired
    private IJwtConnectionManager jwtConnectionManager;

    @Autowired
    private ResasJwtTokenProvider jwtTokenProvider;

    /**
     * Récupère toutes les réservations.
     */
    public List<Reservation> getAllReservations() {
        return reservationDao.findAll().stream().toList();
    }

    /**
     * Récupère toutes les réservations sous forme de DTO.
     */
    public ReservationsResponseDto getAllReservationsDto() {
        List<String> listIdResa = reservationDao.findAll().stream()
                .filter(res -> res != null) // Filtrer les éléments nuls
                .map(res -> reservationDao.getId(res).toString()) // Mapper les éléments restants pour récupérer leur ID
                .toList();

        return ReservationsResponseDto.of(listIdResa);
    }

    /**
     * Crée une nouvelle réservation.
     */
    public URI createReservationDto(ReservationRequestDto reservationRequestDTO, HttpServletRequest request, HttpServletResponse response) {
        String username = jwtConnectionManager.getUser(request);

        if (username == null) {
            throw new IllegalStateException("Utilisateur non connecté.");
        }


        if (reservationRequestDTO == null || reservationRequestDTO.courtId() == null) {
            throw new IllegalArgumentException("Les informations de réservation sont incomplètes.");
        }

        // Création de la réservation
        Reservation reservation = new Reservation(reservationRequestDTO.courtId(), username, reservationRequestDTO.startTime(), reservationRequestDTO.endTime());
        int reservationId = Integer.parseInt(reservationDao.add(reservation).toString());

        String token = request.getHeader("Authorization"); // Récupération du token dans l'en-tête Authorization
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7).trim(); // Supprime "Bearer " et les espaces autour
        }

        //Claims claims = jwtTokenProvider.getClaimsFromToken(token); //erreur
        List<Integer> ownedReservations = reservationDao.findByOwner(username);
        List<Integer> playedReservations = reservationDao.findByPlayer(username);
        Map<String, Object> MAJ= new HashMap<>();
        MAJ.put("own", ownedReservations);
        if(!playedReservations.isEmpty()) {
            MAJ.put("ply", playedReservations);
        }

        jwtConnectionManager.updateUser(request, response, MAJ);

        return URI.create("reservations/" + reservationId);
    }


    /**
     * Récupère une réservation spécifique.
     */
    public ReservationResponseDto getReservation(int id) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        if((reservationDao.findOne(id)==null) && (id < reservationDao.getTailleMaxAtteint())) {
            throw new DeletedReservationException("La réservation a été supprimée");
        }
        return ReservationResponseDto.of(reservationDao.findOne(id));
    }

    /**
     * Récupère les joueurs d'une réservation par son ID.
     */
    public List<String> findPlayersByReservationId(int reservationId) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        return reservationDao.findOne(reservationId).getPlayers();
    }

    /**
     * Récupère les joueurs d'une réservation sous forme de DTO.
     */
    public UsersResponseDto2 findPlayersByReservationIdUserResponseDto(int reservationId) throws InvalidNameException, NameNotFoundException, DeletedReservationException {
        List<String> listeJoueurs = reservationDao.findOne(reservationId).getPlayers();
        return UsersResponseDto2.of(listeJoueurs
                .stream()
                .map(s -> "users/" + s)
                .toList()
        );
    }

    /**
     * Met à jour une réservation existante.
     */
    public void updateReservation(int id, ReservationRequestDto reservationRequestDTO, HttpServletRequest request) throws InvalidNameException, NameNotFoundException {
        String user = jwtConnectionManager.getUser(request);
        Reservation Anciens= reservationDao.findOne(id);

        System.out.println("Entrée dans updateReservationService");

        if (reservationRequestDTO == null || reservationRequestDTO.courtId() == null) {
            throw new IllegalArgumentException("Les informations de réservation sont incomplètes.");
        }

        LocalDateTime StartTime = reservationRequestDTO.startTime();
        LocalDateTime EndTime = reservationRequestDTO.endTime();

        //Dans la nouvelle mis à jour, reservationRequestDTO.startTime() et endTime() peuvent être null
        if (reservationRequestDTO.startTime() == null) {
            StartTime = Anciens.getStartTime();
        }
        if (reservationRequestDTO.endTime() == null) {
            EndTime = Anciens.getEndTime();
        }

        // Mise à jour de la réservation
        reservationDao.update(id, new Reservation(reservationRequestDTO.courtId(), user, StartTime, EndTime));
    }

    /**
     * Supprime une réservation.
     */
    public void deleteReservation(int id, HttpServletRequest request, HttpServletResponse response) throws InvalidNameException, NameNotFoundException, DeletedReservationException {

        reservationDao.deleteById(id);

        String token = request.getHeader("Authorization"); // Récupération du token dans l'en-tête Authorization
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7).trim(); // Supprime "Bearer " et les espaces autour
        }

        String username = jwtConnectionManager.getUser(request);

        //Claims claims = jwtTokenProvider.getClaimsFromToken(token); //erreur
        List<Integer> ownedReservations = reservationDao.findByOwner(username);
        List<Integer> playedReservations = reservationDao.findByPlayer(username);

        if ((ownedReservations == null) || (ownedReservations.isEmpty())) {
            ownedReservations = new ArrayList<>();
        }

        if ((playedReservations == null) || (playedReservations.isEmpty())) {
            playedReservations = new ArrayList<>();
        }

        Map<String, Object> MAJ= new HashMap<>();
        MAJ.put("own", ownedReservations);
        MAJ.put("ply", playedReservations);

        jwtConnectionManager.updateUser(request, response, MAJ);
    }
}
