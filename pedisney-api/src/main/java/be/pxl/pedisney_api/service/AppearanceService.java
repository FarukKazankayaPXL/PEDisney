package be.pxl.pedisney_api.service;

import java.util.List;

import be.pxl.pedisney_api.api.dto.AppearanceDTO;
import be.pxl.pedisney_api.api.dto.AppearanceRequest;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;

/**
 * Service layer for appearances.
 */
public interface AppearanceService {

    /**
     * Registers a new appearance for the logged-in user.
     *
     * @param loggedInEmail the email address of the logged-in user
     * @param request the appearance data as the user sent it
     * @return the saved appearance, enriched with the data from the Disney API
     * @throws be.pxl.pedisney_api.exception.BadRequestException for invalid coordinates or date, or if the
     * figure does not exist at Disney
     */
    AppearanceDTO registerAppearance(String loggedInEmail, AppearanceRequest request);

    /**
     * Finds all appearances and groups them per Disney figure.
     *
     * @return per figure a list of its appearances
     */
    List<FigureAppearancesDTO> findAllAppearances();

    /**
     * Deletes an appearance
     *
     * @param appearanceId the id of the appearance
     * @param loggedInEmail the email address of the logged-in user
     * @throws be.pxl.pedisney_api.exception.ResourceNotFoundException if the id does not exist
     * @throws be.pxl.pedisney_api.exception.ForbiddenActionException if the appearance belongs to another user
     */
    void deleteAppearance(Long appearanceId, String loggedInEmail);
}
