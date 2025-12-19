package fr.univlyon1.m1if.m1if03.resas_api.filter;

import fr.univlyon1.m1if.m1if03.resas_api.connection.ConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.connection.IJwtConnectionManager;
import fr.univlyon1.m1if.m1if03.resas_api.util.ResasJwtTokenProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filtre d'authentification.
 * N'autorise l'accès qu'aux clients déjà connectés ou ayant rempli le formulaire de la page <code>index.html</code>.
 * Dans ce dernier cas, le filtre crée la session / génère le token de l'utilisateur, crée un objet User et l'ajoute en attribut de la session.
 * Laisse toutefois passer les URLs "/" et "/index.html".
 */
@Component
@Order(1)
@WebFilter
public class AuthenticationFilter extends HttpFilter {
    @Autowired
    private IJwtConnectionManager connectionManager;
    @Autowired
    private ResasJwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Permet de retrouver la fin de l'URL (après l'URL du contexte) -> indépendant de l'URL de déploiement
        String url = request.getRequestURI().replace(request.getContextPath(), "");

        // Laisse passer les URLs ne nécessitant pas d'authentification et les requêtes par des utilisateurs authentifiés
        if(
                (request.getMethod().equals("OPTIONS")) ||
                        (!url.startsWith("/users/") && !url.startsWith("/reservations")) || // /users/ avec un slash à la fin pour laisser passer /users
                        (url.startsWith("/users/") && request.getMethod().equals("DELETE")) ||
//                        (url.equals("/users")) || (url.equals("/users/")) ||
                        (url.equals("/users/login") && request.getMethod().equals("POST")) ||
                        (url.equals("/reservations") && request.getMethod().equals("GET")) ||
                        url.startsWith("/users/hello") ||
                        connectionManager.isConnected(request)
        ) {
            System.out.println("Token non obligatoire dans l'Authentication; isConnected:" + connectionManager.isConnected(request));
            chain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Authorization");
        if(token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            System.out.println("Token trouvé par le filtre Authentication");
            try {
                if(jwtTokenProvider.validateToken(token)) {
                    Claims claims = jwtTokenProvider.getClaimsFromToken(token);
                    request.setAttribute("user", claims.getSubject());
                    request.setAttribute("ownedReservations", claims.get("ownedReservations"));
                    chain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalide.");
                return;
            }
        }
        // Bloque les autres requêtes
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Vous devez vous connecter pour accéder au site.");
    }
}