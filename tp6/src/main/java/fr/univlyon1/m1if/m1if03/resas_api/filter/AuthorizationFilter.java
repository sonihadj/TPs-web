package fr.univlyon1.m1if.m1if03.resas_api.filter;

import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.connection.IJwtConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.util.ResasJwtTokenProvider;
import fr.univlyon1.m1if.m1if03.resas_api.util.UrlDecomposer;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

/**
 * Filtre d'autorisation.
 * Vérifie que l'utilisateur authentifié a le droit d'accéder à certaines ressources.
 * Renvoie un code 403 (Forbidden) sinon.
 *
 * @author Lionel Médini
 */
@Component
@Order(2)
@WebFilter
public class AuthorizationFilter extends HttpFilter {
    @Autowired
    private IJwtConnectionManager connectionManager;

    @Autowired
    private ResasJwtTokenProvider resasJwtTokenProvider;

    // Liste des ressources pour lesquelles renvoyer un 403 si l'utilisateur n'est pas le bon
    private static final String[][] RESOURCES_WITH_AUTHORIZATION = {
            {"PUT", "users", "*"},
            {"GET", "users", "*", "ownedReservations"},
            {"GET", "users", "*", "registeredReservations"},
            {"PUT", "reservations", "*"},
            {"DELETE", "reservations", "*"}
    };

    public void init(FilterConfig config) throws ServletException {
        super.init(config);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        // Si l'utilisateur n'est pas authentifié (mais que la requête a passé le filtre d'authentification), c'est que ce filtre est sans objet
        if(!connectionManager.isConnected(request)) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Vous devez vous connecter pour accéder au site.");
            System.out.println("ici 2: token non trouve par le filter authorization");
            chain.doFilter(request, response);
            return;
        }

        String[] url = UrlDecomposer.getUrlParts(request);

        // Application du filtre pour certaines ressources nécessitant des autorisations spécifiques
        if (Stream.of(RESOURCES_WITH_AUTHORIZATION).anyMatch(pattern -> UrlDecomposer.matchRequest(request, pattern))) {
            // Extraction du token JWT depuis l'en-tête Authorization
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7).trim(); // Supprime le préfixe "Bearer " et les espaces

                try {
                    Claims claims = resasJwtTokenProvider.getClaimsFromToken(token);

                    // Vérification de l'accès pour l'URL "users"
                    if (url[0].equals("users") && url[1].equals(claims.getSubject())) {
                        System.out.println("Accès autorisé aux informations de l'utilisateur.");
                        chain.doFilter(request, response);
                    }
                    // Vérification des réservations et de la propriété
                    else if (url[0].equals("reservations")) {
                        // On vérifie si le token contient une liste de réservations "ownedReservations"
                        List<Integer> ownedReservations = (List<Integer>) claims.get("own");

                        if (ownedReservations != null && ownedReservations.contains(Integer.parseInt(url[1]))) {
                            System.out.println("Accès autorisé à la réservation.");
                            chain.doFilter(request, response);
                        } else {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas propriétaire de cette réservation.");
                        }
                    }
                    else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès non autorisé.");
                    }

                } catch (Exception e) {
                    // Si une erreur survient lors du décodage ou de la validation du token
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalide.");
                }
            } else {
                // Si aucun token JWT n'est trouvé
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token manquant ou invalide.");
            }
        } else {
            // Si aucune règle de filtrage spécifique ne s'applique
            chain.doFilter(request, response);
        }
    }
}
