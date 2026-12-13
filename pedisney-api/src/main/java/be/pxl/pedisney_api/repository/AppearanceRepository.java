package be.pxl.pedisney_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import be.pxl.pedisney_api.domain.Appearance;
import be.pxl.pedisney_api.exception.ResourceNotFoundException;

/**
 * Data layer for {@link Appearance}. {@link JpaRepository} already provides {@code save}, {@code findAll},
 * {@code findById}, {@code delete} and more.
 * Spring creates the implementation itself.
 */
@Repository
public interface AppearanceRepository extends JpaRepository<Appearance, Long> {

    /**
     * Derived query: Spring reads the method name and generates the SQL itself
     * ("find appearances whose user's email field equals ...").
     *
     * @param email the email address of the user
     * @return all appearances of that user (empty list if there are none)
     */
    List<Appearance> findByUserEmail(String email);

    /**
     * Finds an appearance by id and throws a 404 exception if it does not exist, so the service does not
     * have to unwrap an {@code Optional} itself.
     *
     * @param id the id of the appearance
     * @return the appearance found
     * @throws ResourceNotFoundException if there is no appearance with this id
     */
    default Appearance findOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appearance", "id", id));
    }
}
