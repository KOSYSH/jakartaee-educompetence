package ma.ens.educompetence.repository;

import jakarta.persistence.LockModeType;
import ma.ens.educompetence.entity.Account;
import ma.ens.educompetence.entity.RoleCompte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);

    List<Account> findAllByOrderByUsernameAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.active = true and a.role = :role order by a.id")
    List<Account> verrouillerComptesActifs(RoleCompte role);
}
