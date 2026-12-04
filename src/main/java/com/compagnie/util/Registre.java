package com.compagnie.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Stockage en mémoire générique utilisé par les méthodes CRUD de chaque classe.
 *
 * @param <T> type des objets stockés
 */
public class Registre<T> {

    private final Map<String, T> elements = new LinkedHashMap<>();
    private final Function<T, String> cle;

    public Registre(Function<T, String> cle) {
        this.cle = cle;
    }

    /** Create : ajoute un élément. Lève une exception si l'identifiant existe déjà. */
    public T ajouter(T element) {
        if (element == null) {
            throw new IllegalArgumentException("L'élément ne peut pas être null");
        }
        String id = cle.apply(element);
        if (elements.containsKey(id)) {
            throw new IllegalArgumentException("Un élément avec l'identifiant " + id + " existe déjà");
        }
        elements.put(id, element);
        return element;
    }

    /** Read : cherche un élément par son identifiant. */
    public Optional<T> chercher(String id) {
        return Optional.ofNullable(elements.get(id));
    }

    /** Update : remplace l'élément ayant le même identifiant. */
    public T modifier(T element) {
        String id = cle.apply(element);
        if (!elements.containsKey(id)) {
            throw new IllegalArgumentException("Aucun élément avec l'identifiant " + id);
        }
        elements.put(id, element);
        return element;
    }

    /** Delete : supprime un élément. Retourne true s'il existait. */
    public boolean supprimer(String id) {
        return elements.remove(id) != null;
    }

    public List<T> lister() {
        return new ArrayList<>(elements.values());
    }

    public void vider() {
        elements.clear();
    }
}
