package ma.ens.educompetence.service;

import lombok.RequiredArgsConstructor;
import ma.ens.educompetence.entity.Account;
import ma.ens.educompetence.entity.RoleCompte;
import ma.ens.educompetence.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {
    private final AccountRepository comptes;
    private final PasswordEncoder encodeur;

    public record Resume(Long id, String username, RoleCompte role, boolean active) {
        static Resume de(Account compte) {
            return new Resume(compte.getId(), compte.getUsername(), compte.getRole(), compte.isActive());
        }
    }

    public List<Resume> lister() {
        return comptes.findAllByOrderByUsernameAsc().stream().map(Resume::de).toList();
    }

    public Resume consulter(long id) {
        return Resume.de(trouver(id));
    }

    @Transactional
    public void creer(String username, String password, RoleCompte role, boolean active) {
        String identifiant = normaliserIdentifiant(username);
        if (comptes.findByUsername(identifiant).isPresent()) {
            throw new IllegalArgumentException("Cet identifiant est déjà utilisé.");
        }
        comptes.saveAndFlush(new Account(null, identifiant, hacher(password), role, active, 0));
    }

    @Transactional
    public void modifier(long id, RoleCompte role, boolean active, String nouveauPassword) {
        List<Account> administrateurs = comptes.verrouillerComptesActifs(RoleCompte.ADMIN);
        Account compte = trouver(id);
        boolean dernierAdmin = administrateurs.size() == 1 && administrateurs.getFirst().getId() == id;
        if (dernierAdmin && (!active || role != RoleCompte.ADMIN)) {
            throw new IllegalArgumentException("Conservez au moins un compte administrateur actif.");
        }
        compte.setRole(role);
        compte.setActive(active);
        if (nouveauPassword != null && !nouveauPassword.isEmpty()) {
            compte.setPasswordHash(hacher(nouveauPassword));
        }
    }

    @Transactional
    public void initialiser(String username, String password) {
        if (comptes.count() != 0) {
            return;
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalStateException("Définissez EDU_ADMIN_PASSWORD pour créer le premier administrateur.");
        }
        comptes.saveAndFlush(new Account(null, normaliserIdentifiant(username),
                hacher(password), RoleCompte.ADMIN, true, 0));
    }

    private Account trouver(long id) {
        return comptes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable."));
    }

    private static String normaliserIdentifiant(String username) {
        String identifiant = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
        if (!identifiant.matches("[a-z0-9][a-z0-9._-]{2,59}")) {
            throw new IllegalArgumentException("Utilisez 3 à 60 caractères : lettres, chiffres, point, tiret ou soulignement.");
        }
        return identifiant;
    }

    private String hacher(String password) {
        if (password == null || password.isBlank() || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Le mot de passe doit compter au moins 12 caractères et au plus 72 octets.");
        }
        return encodeur.encode(password);
    }
}
