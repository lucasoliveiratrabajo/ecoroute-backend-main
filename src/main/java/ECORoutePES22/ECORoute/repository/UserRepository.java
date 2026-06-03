package ECORoutePES22.ECORoute.repository;

import ECORoutePES22.ECORoute.model.Team;
import ECORoutePES22.ECORoute.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

//Command to enter root: sudo su
//Connection redirect iptables: iptables -t nat -A PREROUTING -p tcp --dport 8089 -j REDIRECT --to-port 5432
//Change port 22 for deploy: iptables -t nat -A PREROUTING -p tcp --dport 8082 -j REDIRECT --to-port 22

/*
 * jpaRepository default functions:
 * saveAll(): Saves all given entities.
 * getById(): Returns a reference to the entity by its ID.
 * flush(): Flushes all pending changes to the database.
 * saveAndFlush(): Saves an entity and flushes changes instantly.
 * deleteAllInBatch(): Deletes multiple entities in a single batch query.
 * */

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    @Query("SELECT COUNT (*) FROM User u WHERE u.team = :t")
    int countByTeam(@Param("t") Team t);

    List<User> findByTeamAndGamepointsGreaterThan(Team equipPerdedor, int points);
}