package fr.univlyon1.m1if.m1if03.servlets;

import fr.univlyon1.m1if.m1if03.classes.Resa;
import fr.univlyon1.m1if.m1if03.classes.User;
import fr.univlyon1.m1if.m1if03.daos.Dao;
import fr.univlyon1.m1if.m1if03.daos.UserDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "Init", urlPatterns = {"/init"}, loadOnStartup = 1)
public class Init extends HttpServlet {
    private Dao<User> users;
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        users = new UserDao(); //initialiser le dao des utilisateurs
        List<Resa> resas = new ArrayList<>();
        ServletContext context = config.getServletContext();
        context.setAttribute("users", users);
        context.setAttribute("resas", resas);
    }
}
