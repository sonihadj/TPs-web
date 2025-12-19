package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.Resa;
import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.exceptions.MissingParameterException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import fr.univlyon1.m1if.m1if03.daos.Dao;
/**
 * Cette servlet gère la liste des réservations.
 * Elle permet actuellement d'afficher la liste et de créer de nouvelles réservations.
 * Elle devra aussi permettre de modifier l'état d'un réservation
 */
@WebServlet(name = "ResaList", value = "/resalist")
public class ResaList extends HttpServlet {
    // Format des dates
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        config.getServletContext().setAttribute("resas", new ArrayList<Resa>());

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        List<Resa> resas = (List<Resa>) getServletContext().getAttribute("resas");
        Dao<User> userDao = (Dao<User>) getServletContext().getAttribute("users");
        request.setAttribute("resas", resas);
        //res dasn la requete pour la vue
        request.setAttribute("users", userDao.findAll());
        request.getRequestDispatcher("/WEB-INF/components/resalist.jsp").forward(request, response);

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {

            List<Resa> resas = (List<Resa>) this.getServletContext().getAttribute("resas");
            Dao<User> userDao = (Dao<User>) this.getServletContext().getAttribute("users");
            User currentUser = (User) request.getSession().getAttribute("user");
            String currentUserId = currentUser.getLogin();
            switch (request.getParameter("operation")) {
                case "add":
                    addResas(request, resas, currentUser);
                    break;
                case "update":
                    updateResas(request, resas, currentUser);
                    break;
                default:
                    throw new UnsupportedOperationException("Opération non prise en charge.");
            }
            doGet(request, response);
            //recharger la liste des res apres l'operation
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }
    private void addResas(HttpServletRequest request, List<Resa> resas, User currentUser) throws MissingParameterException{
        String title = request.getParameter("title");
        String startDate = request.getParameter("startDate");
        String startTime = request.getParameter("startTime");
        String duration = request.getParameter("duration");

        if(title == null || startDate == null || startTime == null || duration == null) {
            throw new MissingParameterException("parametres insuffisants!");
        }

        LocalDateTime startDateTime = LocalDateTime.parse(startDate+ " " + startTime, FORMATTER);
        Duration durationTime = Duration.parse("PT" + duration + "M");
        resas.add(new Resa(title, currentUser.getLogin(), startDateTime, durationTime));
    }

    private void updateResas(HttpServletRequest request, List<Resa> resas, User currentUser) throws NumberFormatException{
        int index = Integer.parseInt(request.getParameter("index"));
        Resa resa = resas.get(index);

        if (request.getParameter("toggle") != null) {
            if (request.getParameter("toggle").equals("M'inscrire")) {
                resa.addPlayerId(currentUser.getLogin());
            } else {
                resa.removePlayerId(currentUser.getLogin());
            }
        }

        if (request.getParameter("comment") != null) {
            resa.addComment(request.getParameter("commentData"));
        }
    }

}
