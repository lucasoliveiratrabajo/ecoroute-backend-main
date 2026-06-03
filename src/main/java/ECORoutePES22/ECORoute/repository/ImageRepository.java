package ECORoutePES22.ECORoute.repository;

import ECORoutePES22.ECORoute.model.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {

    boolean existsByAppDefaultTrue();

    @Query("SELECT i.id FROM Image i WHERE i.appDefault = true")
    List<Long> getDefaultImageId();

}