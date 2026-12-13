package be.pxl.pedisney_api.api.dto;

import java.util.List;

/**
 * All appearances of one Disney figure, for {@code GET /disney/appearance}.
 *
 * @param figure the name of the figure
 * @param disneyId the id of the figure at Disney
 * @param appearances all appearances of this figure
 */
public record FigureAppearancesDTO(
        String figure,
        Long disneyId,
        List<AppearanceSummaryDTO> appearances) {
}
