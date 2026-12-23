package ma.ens.educompetence.security;

import lombok.RequiredArgsConstructor;
import ma.ens.educompetence.entity.Account;
import ma.ens.educompetence.repository.AccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CompteDetailsService implements UserDetailsService {
    private final AccountRepository comptes;

    @Override
    public UserDetails loadUserByUsername(String username) {
        String identifiant = username.strip().toLowerCase(Locale.ROOT);
        return comptes.findByUsername(identifiant).map(CompteConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable."));
    }

    public boolean sessionValide(CompteConnecte principal) {
        return comptes.findById(principal.id).filter(Account::isActive)
                .filter(compte -> compte.getVersion() == principal.version).isPresent();
    }

    public static final class CompteConnecte extends User {
        private final long id;
        private final long version;

        CompteConnecte(Account compte) {
            super(compte.getUsername(), compte.getPasswordHash(), compte.isActive(), true, true, true,
                    List.of(new SimpleGrantedAuthority("ROLE_" + compte.getRole().name())));
            id = compte.getId();
            version = compte.getVersion();
        }
    }
}
