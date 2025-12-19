package fr.univlyon1.m1if.m1if03.resas_api.service.jwt;

import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.connection.IJwtConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.dto.jwt.*;
import fr.univlyon1.m1if.m1if03.resas_api.dto.UsersResponseDto;
import fr.univlyon1.m1if.m1if03.resas_api.dto.LinkDto;
import fr.univlyon1.m1if.m1if03.resas_api.model.User;
import fr.univlyon1.m1if.m1if03.resas_api.dao.ReservationDao;
import fr.univlyon1.m1if.m1if03.resas_api.dao.UserDao;
import fr.univlyon1.m1if.m1if03.resas_api.util.UrlDecomposer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Méthodes de service du contrôleur de ressources sur les utilisateurs.
 */
@Service
public class UserResourceService {

    @Autowired
    private UserDao userDao;
    @Autowired
    private ReservationDao reservationDao;
    @Autowired
    private IJwtConnectionManager connectionManager;

    public List<User> getAllUsers() {
        return userDao.findAll().stream().toList();
    }

    public UsersResponseDto getAllUsersDto() {
        return new UsersResponseDto(userDao
                .findAll().stream()
                .map(User::getLogin)
                .map(s -> "users/" + s)
                .map(LinkDto::new)
                .toList()
        );
    }

    public URI createUser(User user) throws NameAlreadyBoundException {
        userDao.add(user); // throw new NameAlreadyBoundException(key.toString()); si le login existe déjà
        return URI.create("users/" + user.getLogin());
    }

    public User getUser(String login) throws NameNotFoundException {
        return userDao.findOne(login);
    }

    public UserResponseDto getUserDto(String login) throws NameNotFoundException {
        User user = userDao.findOne(login);
        List<LinkDto> ownedReservations = reservationDao
                .findByOwner(login).stream()
                .map(id -> "reservations/" + id)
                .map(LinkDto::new)
                .toList();
        return new UserResponseDto(user.getLogin(), user.getName(), ownedReservations);
    }

    public void updateUser(String login, UpdateUserRequestDto userMAJ, HttpServletRequest request, HttpServletResponse response) throws NameNotFoundException {
        try {

            if(userMAJ.login() != null){ // on a le login et name => création d'un nouveau user
                try{ // dernière vérification si l'utilisateur n'existe pas dans la base
                    User user = userDao.findByLogin(login); // NameNotFoundException si login pas dans le dao.
                } catch (NameNotFoundException e) {
                    createUser(new User(userMAJ.login(), userMAJ.name()));
                    throw e;
                }
            }

            // Vérification si l'utilisateur est authentifié
            String authenticatedUser = connectionManager.getUser(request);
            if (authenticatedUser == null) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Accès interdit : l'utilisateur n'est pas connecté."
                );
            }

            // Vérification si l'utilisateur connecté correspond au login ciblé
            if (!authenticatedUser.equals(login)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Accès interdit : vous n'êtes pas autorisé à modifier cet utilisateur."
                );
            }

            // Mise à jour de l'utilisateur
            userDao.update(login, new User(userMAJ.login(), userMAJ.name()));

            // Mise à jour des propriétés dans la session: à cette stade du code,
            // uthenticatedUser != null => il y a un token
            Map<String, Object> props = new HashMap<>();
            props.put("name", userMAJ.name());
            connectionManager.updateUser(request, response, props);
        } catch (ResponseStatusException e) {
            // Propagation des erreurs connues
            throw e;
        } catch (IllegalArgumentException e) {
            // Gestion des données invalides
            throw new IllegalArgumentException("Les données de mise à jour sont incorrectes.", e);
        } catch (Exception e) {
            // Gestion des erreurs non prévues
            throw new RuntimeException("Erreur inattendue lors de la mise à jour de l'utilisateur.", e);
        }
    }


    public void deleteUser(String login) throws NameNotFoundException {
        try{
            userDao.findOne(login); // il renvoie un NameNotFoundException si aucun login n'est trouvé
        } catch (NameNotFoundException e) {
            throw e;
        }
        userDao.deleteById(login);
    }

    public NamePropertyUserResponseDto getUserName(String login) throws NameNotFoundException {
        return new NamePropertyUserResponseDto(userDao.findOne(login).getName());
    }

    public OwnedReservationsPropertyUserResponseDto getReservationsOwnedByUser(String userId) throws NameNotFoundException {
        userDao.findByLogin(userId); // throw un NameNotFoundException qui throw un NotFoundExeption
        //donc 404 si l'utilisateur n'existe pas
        return new OwnedReservationsPropertyUserResponseDto(reservationDao
                .findByOwner(userId).stream()
                .map(id -> "reservations/" + id)
                .map(LinkDto::new)
                .toList()
        );
    }

    public String getReservationOwnedByUserSubProperty(String userId, int reservationIndex, HttpServletRequest request) throws IndexOutOfBoundsException {
        List<Integer> reservations = reservationDao.findByOwner(userId);
        String urlEnd = UrlDecomposer.getUrlEnd(request, 4);
        return reservations.get(reservationIndex) + urlEnd;
    }

    public RegisteredReservationsPropertyUserResponseDto getReservationsPlayedByUser(String userId, HttpServletRequest request) {

        // Vérification de l'authentification et de l'autorisation
        String loggedInUser = connectionManager.getUser(request);

        if (loggedInUser == null) {
            // Si l'utilisateur n'est pas connecté, retourner 403
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur non authentifié.");
        }

        if (!loggedInUser.equals(userId)) {
            // Si l'utilisateur connecté tente d'accéder à un autre utilisateur
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit : Vous ne pouvez pas accéder aux réservations d'un autre utilisateur.");
        }

        return new RegisteredReservationsPropertyUserResponseDto(reservationDao
                .findByPlayer(userId).stream()
                .map(id -> "reservations/" + id)
                .map(LinkDto::new)
                .toList()
        );
    }

    public String getReservationPlayedByUserSubProperty(String userId, int reservationIndex, HttpServletRequest request) throws IndexOutOfBoundsException {
        List<Integer> reservations = reservationDao.findByPlayer(userId);
        String urlEnd = UrlDecomposer.getUrlEnd(request, 4);
        return reservations.get(reservationIndex) + urlEnd;
    }
}
