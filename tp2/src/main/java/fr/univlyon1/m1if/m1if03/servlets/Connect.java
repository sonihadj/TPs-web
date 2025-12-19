package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.User;

import fr.univlyon1.m1if.m1if03.daos.Dao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InvalidNameException;
import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.io.IOException;

/**
 * Cette servlet initialise les objets communs à toute l'application,
 * récupère les infos de l'utilisateur pour les placer dans sa session
 * et affiche l'interface du chat (sans modifier l'URL).
 * &Agrave; noter le fait que l'URL à laquelle elle répond ("/resas") n'est pas le nom de la servlet.
 */
@WebServlet(name = "Connect", value = "/resas")
public class Connect extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String operation = request.getParameter("operation");
        Dao<User> users = (Dao<User>) getServletContext().getAttribute("users");
        if("login".equals(operation)) {
            String login = request.getParameter("login");
            String name = request.getParameter("name");
            if(login == null || name == null || login.isEmpty() || name.isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "les parametres sont requis");
                return;
            }

            User user = new User(login, name);
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);

            try {
                users.add(user);
                request.getRequestDispatcher("/WEB-INF/components/interface.jsp").forward(request, response);
            } catch (NameAlreadyBoundException e) {
                response.sendError(HttpServletResponse.SC_CONFLICT);
            }
        }else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "operation invalide");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String operation = request.getParameter("operation");
        Dao<User> users = (Dao<User>) getServletContext().getAttribute("users");
        if("logout".equals(operation)) {
            HttpSession session = request.getSession(false);
            String login = null;
            try{
                if(session == null) {
                    throw new NullPointerException("session is null");
                }
                User user = (User) session.getAttribute("user");
                if(user == null) {
                    throw new NullPointerException("user is null");
                }
                login = user.getLogin();
                session.invalidate();
                users.deleteById(login);
                response.sendRedirect("index.html");
            }catch (NameNotFoundException | InvalidNameException e){
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "login erroné");
            }catch (NullPointerException e){
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            }
        }else{
            response.sendRedirect("index.html");
        }

    }
}
