package be.pxl.pedisney_api.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import be.pxl.pedisney_api.api.dto.AppearanceDTO;
import be.pxl.pedisney_api.api.dto.AppearanceRequest;
import be.pxl.pedisney_api.api.dto.FigureAppearancesDTO;
import be.pxl.pedisney_api.domain.Appearance;
import be.pxl.pedisney_api.domain.User;
import be.pxl.pedisney_api.exception.BadRequestException;
import be.pxl.pedisney_api.exception.ForbiddenActionException;
import be.pxl.pedisney_api.repository.AppearanceRepository;
import be.pxl.pedisney_api.repository.UserRepository;
import be.pxl.pedisney_api.repository.disney.DisneyApiClient;
import be.pxl.pedisney_api.repository.disney.DisneyCharacter;
import be.pxl.pedisney_api.service.AppearanceService;
import be.pxl.pedisney_api.service.AppearanceStatistics;

/**
 * Implementation of the {@link AppearanceService}
 *
 * <p>Checks the coordinates and the date, looks up the figure in the Disney API and saves the appearance
 * via the repository.
 */
@Service
public class AppearanceServiceImpl implements AppearanceService {

    private final AppearanceRepository appearanceRepository;
    private final UserRepository userRepository;
    private final DisneyApiClient disneyApiClient;
    private final AppearanceStatistics appearanceStatistics;

    /**
     * Constructor injection
     *
     * @param appearanceRepository storage of appearances
     * @param userRepository looking up the logged-in user
     * @param disneyApiClient client for the external Disney API
     * @param appearanceStatistics stream logic for grouping per figure
     */
    public AppearanceServiceImpl(AppearanceRepository appearanceRepository,
                                 UserRepository userRepository,
                                 DisneyApiClient disneyApiClient,
                                 AppearanceStatistics appearanceStatistics) {
        this.appearanceRepository = appearanceRepository;
        this.userRepository = userRepository;
        this.disneyApiClient = disneyApiClient;
        this.appearanceStatistics = appearanceStatistics;
    }

    /**
     * Registers an appearance.
     *
     * <p>Order: look up the user, check coordinates and date, search the figure in the Disney API
     * (exact name), save the appearance and return it as a DTO. The {@code parkAttractions} come from the
     * Disney API and are not stored in the database. 
     *
     * @param loggedInEmail the email address of the logged-in user
     * @param request the appearance data
     * @return the saved appearance with the parkAttractions of the figure
     * @throws BadRequestException for invalid coordinates or date, or if the figure is not found
     */
    @Override
    public AppearanceDTO registerAppearance(String loggedInEmail, AppearanceRequest request) {
        User user = userRepository.findByEmailOrThrow(loggedInEmail);
        validateCoordinate("latitude", request.latitude(), 90);
        validateCoordinate("longitude", request.longitude(), 180);
        LocalDateTime dateTime = parseDateTime(request.dateTime());
        String notes = request.notes() == null ? "" : request.notes();

        DisneyCharacter character = disneyApiClient.findCharacterByExactName(request.figure())
                .orElseThrow(() -> new BadRequestException(
                        "No Disney figure found with the exact name: " + request.figure()));

        Appearance appearance = new Appearance(character.name(), character.id(),
                request.latitude(), request.longitude(), dateTime, notes, user);
        Appearance saved = appearanceRepository.save(appearance);

        List<String> parkAttractions = character.parkAttractions() == null
                ? List.of() : character.parkAttractions();
        return new AppearanceDTO(saved.getFigure(), saved.getId(), saved.getDisneyId(), parkAttractions,
                saved.getLatitude(), saved.getLongitude(), saved.getDateTime(), saved.getNotes());
    }

    /**
     * Fetches all appearances and lets {@link AppearanceStatistics} group them per figure.
     *
     * @return the appearances grouped per Disney figure
     */
    @Override
    public List<FigureAppearancesDTO> findAllAppearances() {
        return appearanceStatistics.groupByFigure(appearanceRepository.findAll());
    }

    /**
     * Deletes an appearance after checking the owner.
     *
     * @param appearanceId the id of the appearance
     * @param loggedInEmail the email address of the logged-in user
     * @throws ForbiddenActionException if the appearance belongs to another user
     */
    @Override
    public void deleteAppearance(Long appearanceId, String loggedInEmail) {
        Appearance appearance = appearanceRepository.findOrThrow(appearanceId);
        if (!appearance.getUser().getEmail().equals(loggedInEmail)) {
            throw new ForbiddenActionException("You can only delete your own appearances");
        }
        appearanceRepository.delete(appearance);
    }

    /**
     * Checks that a coordinate is a decimal number within the allowed range.
     * Latitude runs from -90 to 90, longitude from -180 to 180.
     *
     * @param field the name of the field, for the error message
     * @param value the value as text
     * @param maxAbsoluteValue the largest allowed absolute value (90 or 180)
     * @throws BadRequestException if the value is not a number or is out of range
     */
    private void validateCoordinate(String field, String value, double maxAbsoluteValue) {
        try {
            if (Math.abs(Double.parseDouble(value)) > maxAbsoluteValue) {
                throw new BadRequestException(field + " must be between -" + maxAbsoluteValue
                        + " and " + maxAbsoluteValue);
            }
        } catch (NumberFormatException e) {
            throw new BadRequestException(field + " must be a decimal number");
        }
    }

    /**
     * Converts the text to a {@link LocalDateTime} (format {@code yyyy-MM-ddTHH:mm:ss}). If no
     * date was given, the current time is used.
     *
     * @param dateTime the date as text or {@code null}
     * @return the date and time
     * @throws BadRequestException if the text does not have the correct format
     */
    private LocalDateTime parseDateTime(String dateTime) {
        if (dateTime == null) {
            return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        }
        try {
            return LocalDateTime.parse(dateTime);
        } catch (DateTimeParseException e) {
            throw new BadRequestException("dateTime must have the format yyyy-MM-ddTHH:mm:ss");
        }
    }
}
