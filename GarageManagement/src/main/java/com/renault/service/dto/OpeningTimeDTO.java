package com.renault.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.renault.domain.OpeningTime} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class OpeningTimeDTO implements Serializable {

    private Long id;

    @NotNull
    private String dayOfWeek;

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;

    private Long garageId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public Long getGarageId() {
        return garageId;
    }

    public void setGarageId(Long garageId) {
        this.garageId = garageId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OpeningTimeDTO)) {
            return false;
        }

        OpeningTimeDTO openingTimeDTO = (OpeningTimeDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, openingTimeDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "OpeningTimeDTO{" +
            "id=" + getId() +
            ", dayOfWeek='" + getDayOfWeek() + "'" +
            ", startTime='" + getStartTime() + "'" +
            ", endTime='" + getEndTime() + "'" +
            ", garage=" + getGarageId() +
            "}";
    }
}
