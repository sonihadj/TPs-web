package fr.univlyon1.m1if.m1if03.filters;

import fr.univlyon1.m1if.m1if03.classes.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
@WebFilter(filterName = "Author", urlPatterns = {"/WEB-INF/components/userlist.jsp"})
public class Author extends HttpFilter implements Filter {
        @Override
        public void init(FilterConfig filterConfig) throws ServletException {
            super.init(filterConfig);
        }

        @Override
        protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
            if (request.getMethod().equalsIgnoreCase("POST")) {
                if(request.getSession(false) == null || request.getSession(false).getAttribute("user") == null) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Connectez vous");
                    return;
                }


                User user = (User) request.getSession(false).getAttribute("user");
                String login = request.getParameter("login");
                if(login == null || !login.equals(user.getLogin())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "vous n'etes pasauthorisé");
                    return;
                }

            }

           chain.doFilter(request, response);
        }

}