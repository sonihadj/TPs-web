package fr.univlyon1.m1if.m1if03.resas_api.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Utilisateur de l'application.
 * Cette classe pourra être améliorée dans la suite de l'UE.
 */
public class User {
    private final String login;
    private List<String> name = new ArrayList<>();

    public User(String login, String name) {
        this.login = login;
        this.name.add(name);
    }

    public String getLogin() {
        return login;
    }

    public String getName() {
        return name.getFirst();
    }

    public void setName(String name) {
        this.name.set(0, name);
    } // la liste n'est pas sensé etre
    // vide quand on accède à cette fonction.

    public List<String> getListName() { return name;}

    public void addName(String newName) {
        this.name.addFirst(newName);
    }
}
