package be.pxl.pedisney_api.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Entity for the {@code appearances} table
 * 
 * <p>The name and Disney id of the figure are stored, the attractions are not (they come live from the
 * Disney API). Each appearance belongs to exactly one {@link User} ({@code @ManyToOne}); {@code optional = false}
 * means the link is required.
 *
 */
@Entity
@Table(name = "appearances")
public class Appearance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String figure;
    private Long disneyId;
    private String latitude;
    private String longitude;
    private LocalDateTime dateTime;
    @Column(length = 1000)
    private String notes;
    @ManyToOne(optional = false)
    private User user;

    /**
     * Empty constructor JPA needs to create entities from the database. Do not use it yourself.
     */
    public Appearance() {
        // JPA only
    }

    /**
     * Creates a new appearance (without an id yet; the database assigns it on save).
     *
     * @param figure the name of the figure
     * @param disneyId the id of the figure at Disney
     * @param latitude the latitude as text
     * @param longitude the longitude as text
     * @param dateTime when the figure was spotted
     * @param notes free-form notes
     * @param user the user who spotted the figure
     */
    public Appearance(String figure, Long disneyId, String latitude, String longitude,
                      LocalDateTime dateTime, String notes, User user) {
        this.figure = figure;
        this.disneyId = disneyId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.dateTime = dateTime;
        this.notes = notes;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFigure() {
        return figure;
    }

    public void setFigure(String figure) {
        this.figure = figure;
    }

    public Long getDisneyId() {
        return disneyId;
    }

    public void setDisneyId(Long disneyId) {
        this.disneyId = disneyId;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
