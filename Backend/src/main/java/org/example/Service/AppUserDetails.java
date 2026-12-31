package org.example.Service;

import org.example.model.User;
import org.springframework.security.core.authority.AuthorityUtils;

/**
 * L'utilisateur connecté, tel que Spring Security le garde dans la session.
 * Pour Spring, "username" veut dire "identifiant de connexion" : chez nous, c'est l'email.
 * On y ajoute l'id, qui sert à vérifier les droits, et le nom à afficher.
 */
public class AppUserDetails extends org.springframework.security.core.userdetails.User {

    private final Long id;
    private final String displayName;

    // blocked = trop de mots de passe faux : Spring refuse alors la connexion sans regarder le mot de passe
    public AppUserDetails(User user, boolean blocked) {
        super(user.getEmail(), user.getPasswordHash(), true, true, true, !blocked, AuthorityUtils.createAuthorityList("ROLE_" + user.getRole().name()));
        this.id = user.getId();
        this.displayName = user.getUsername();
    }

    public Long getId() { return id; }

    public String getDisplayName() { return displayName; }
}
