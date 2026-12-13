package be.pxl.pedisney_api.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import be.pxl.pedisney_api.api.dto.AppearanceDTO;
import be.pxl.pedisney_api.api.dto.AppearanceRequest;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.service.AppearanceService;
import jakarta.validation.Valid;

/**
 * REST controller of the API layer for registering, retrieving and deleting appearances
 * (spotting a Disney figure).
 *
 * <p>The controller contains no logic itself: it converts JSON to objects, has the input validated with
 * {@code @Valid}, passes on the logged-in user and delegates everything to the {@link AppearanceService}.
 * It only knows the service's interface and works exclusively with DTOs, never with entities.
 */
@RestController
@RequestMapping("/disney/appearance")
public class AppearanceController {

    private final AppearanceService appearanceService;

    /**
     * Constructor injection
     *
     * @param appearanceService the service with the business logic for appearances
     */
    public AppearanceController(AppearanceService appearanceService) {
        this.appearanceService = appearanceService;
    }

    /**
     * {@code POST /disney/appearance}: registers that the logged-in user has spotted a Disney figure.
     *
     * <p>{@code @Valid} makes Spring check the annotations in {@link AppearanceRequest}. On an error
     * {@code GlobalExceptionHandler} responds with 400. {@code authentication.getName()} is the email address
     * of the user who logged in via Basic Auth.
     *
     * @param appearanceRequest the JSON body with figure, latitude, longitude and optionally dateTime and notes
     * @param authentication the logged-in user (filled in by Spring Security)
     * @return the new appearance, enriched with the data from the Disney API, with status 201 Created
     */
    @PostMapping
    public ResponseEntity<AppearanceDTO> registerAppearance(@RequestBody @Valid AppearanceRequest appearanceRequest,
                                                            Authentication authentication) {
        return new ResponseEntity<>(
                appearanceService.registerAppearance(authentication.getName(), appearanceRequest),
                HttpStatus.CREATED);
    }

    /**
     * {@code GET /disney/appearance}: returns all appearances of all users,
     * grouped per Disney figure.
     *
     * @return per figure a list of all appearances of that figure (status 200)
     */
    @GetMapping
    public List<FigureAppearancesDTO> getAllAppearances() {
        return appearanceService.findAllAppearances();
    }

    /**
     * {@code DELETE /disney/appearance/{appearanceId}}: deletes an appearance.
     *
     * <p>Only the user who registered the appearance may delete it (otherwise 403). If the id does not
     * exist, a 404 follows. The method returns {@code void}, which gives status 200 in Spring.
     *
     * @param appearanceId the id from the URL
     * @param authentication the logged-in user
     */
    @DeleteMapping("/{appearanceId}")
    public void deleteAppearance(@PathVariable Long appearanceId, Authentication authentication) {
        appearanceService.deleteAppearance(appearanceId, authentication.getName());
    }
}
