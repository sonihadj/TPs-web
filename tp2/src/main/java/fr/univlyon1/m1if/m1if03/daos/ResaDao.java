package fr.univlyon1.m1if.m1if03.daos;

import fr.univlyon1.m1if.m1if03.classes.Resa;
import javax.naming.NameNotFoundException;
import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;
public class ResaDao extends AbstractListDao<Resa> {

    public List<Resa> findByUser(String userLogin) {
        return collection.stream()
                .filter(resa -> resa != null && resa.getPlayersId().stream()
                        .anyMatch(playerId -> playerId.equals(userLogin)))
                .collect(Collectors.toList());
    }

    public Resa findByTitle(String title) throws NameNotFoundException {
        return collection.stream()
                .filter(resa -> resa != null && title.equals(resa.getTitle()))
                .findFirst()
                .orElseThrow(() -> new NameNotFoundException("Réservation non trouvée avec titre : " + title));
    }

    @Override
    public Resa findOne(Serializable id) throws NameNotFoundException {
        return collection.stream()
                .filter(resa -> resa != null && resa.hashCode() == (int) id)
                .findFirst()
                .orElseThrow(() -> new NameNotFoundException("Réservation non trouvée avec l'ID : " + id));
    }

    @Override
    public List<Resa> findAll() {
        return super.findAll().stream().map(resa -> (Resa) resa).collect(Collectors.toList());
    }

    @Override
    protected Serializable getKeyForElement(Resa resa) {
        return resa.hashCode();
    }

    public Serializable add(Resa resa) {
        return super.add(resa);
    }
    @Override
    public void deleteById(Serializable id) throws NameNotFoundException {
        Resa resa = findOne(id);
        this.collection.remove(resa);
    }
}
