package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.daos.Dao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InvalidNameException;
import javax.naming.NameNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@WebServlet(name = "UserList", value = "/userlist")
public class UserList extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        Dao<User> userDao = (Dao<User>) getServletContext().getAttribute("users");
        Collection<User> userCollection = userDao.findAll();
        List<User> users = new ArrayList<>(userCollection);
        req.setAttribute("users", users);
        req.getRequestDispatcher("/WEB-INF/components/userlist.jsp").forward(req, resp);

    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String action = req.getParameter("action");

        if ("update".equals(action)) {
            // Récupérer le login et le nouveau nom de l'utilisateur
            String login = req.getParameter("login");
            String newName = req.getParameter("name");

            if (login == null || newName == null || login.isEmpty() || newName.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Paramètres de modification manquants.");
                return;
            }

            Dao<User> userDao = (Dao<User>) getServletContext().getAttribute("users");

            try {
                User user = userDao.findOne(login);
                user.setName(newName);
                resp.sendRedirect(req.getContextPath() + "/interface");
            } catch (NameNotFoundException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Utilisateur non trouvé");
            } catch (InvalidNameException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
