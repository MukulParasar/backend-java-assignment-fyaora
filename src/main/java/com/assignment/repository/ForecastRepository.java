package com.assignment.repository;

import com.assignment.model.ForecastRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link ForecastRecord} entities.
 *
 * <p>Provides standard CRUD operations inherited from {@link JpaRepository},
 * plus a custom query to look up a forecast by its calendar date.
 */
@Repository
public interface ForecastRepository extends JpaRepository<ForecastRecord, Long> {

    /**
     * Finds a forecast record for the given date, if one exists.
     *
     * @param date the calendar date to search for
     * @return an {@link Optional} containing the record, or empty if none found
     */
    Optional<ForecastRecord> findByDate(LocalDate date);
}
