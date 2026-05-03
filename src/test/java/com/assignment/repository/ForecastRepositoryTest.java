package com.assignment.repository;

import com.assignment.model.ForecastRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository layer tests using {@link DataJpaTest}.
 *
 * <p>Spins up an in-memory H2 database with the auto-generated schema
 * and verifies the custom {@code findByDate} query and basic CRUD.
 */
@DataJpaTest
class ForecastRepositoryTest {

    @Autowired
    private ForecastRepository forecastRepository;

    @Test
    @DisplayName("Save and findByDate → retrieves correct record")
    void saveAndFindByDate_returnsRecord() {
        LocalDate today = LocalDate.now();
        ForecastRecord record = new ForecastRecord(today, 28.5, 75.0, 11.0);
        forecastRepository.save(record);

        Optional<ForecastRecord> found = forecastRepository.findByDate(today);

        assertThat(found).isPresent();
        assertThat(found.get().getMaxTemperature()).isEqualTo(28.5);
        assertThat(found.get().getMaxHumidity()).isEqualTo(75.0);
        assertThat(found.get().getMaxWindSpeed()).isEqualTo(11.0);
    }

    @Test
    @DisplayName("findByDate for non-existent date → Optional.empty()")
    void findByDate_noRecord_returnsEmpty() {
        Optional<ForecastRecord> found = forecastRepository.findByDate(LocalDate.of(2000, 1, 1));
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Saving record with null metrics → persisted as null")
    void save_nullMetrics_persistedCorrectly() {
        ForecastRecord record = new ForecastRecord(LocalDate.now().minusDays(1), null, null, null);
        ForecastRecord saved = forecastRepository.save(record);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getMaxTemperature()).isNull();
        assertThat(saved.getMaxHumidity()).isNull();
        assertThat(saved.getMaxWindSpeed()).isNull();
    }

    @Test
    @DisplayName("Updating existing record → latest values are returned")
    void update_existingRecord_returnsUpdatedValues() {
        LocalDate date = LocalDate.now().minusDays(2);
        ForecastRecord initial = forecastRepository.save(new ForecastRecord(date, 10.0, 40.0, 3.0));

        // Simulate update
        initial.setMaxTemperature(35.0);
        initial.setMaxHumidity(90.0);
        forecastRepository.save(initial);

        Optional<ForecastRecord> updated = forecastRepository.findByDate(date);
        assertThat(updated).isPresent();
        assertThat(updated.get().getMaxTemperature()).isEqualTo(35.0);
        assertThat(updated.get().getMaxHumidity()).isEqualTo(90.0);
        assertThat(updated.get().getMaxWindSpeed()).isEqualTo(3.0);
    }

    @Test
    @DisplayName("Multiple records for different dates can coexist")
    void multipleRecords_differentDates_allPersisted() {
        LocalDate d1 = LocalDate.now().minusDays(3);
        LocalDate d2 = LocalDate.now().minusDays(4);

        forecastRepository.save(new ForecastRecord(d1, 20.0, 50.0, 6.0));
        forecastRepository.save(new ForecastRecord(d2, 25.0, 60.0, 9.0));

        assertThat(forecastRepository.findByDate(d1)).isPresent();
        assertThat(forecastRepository.findByDate(d2)).isPresent();
        assertThat(forecastRepository.count()).isGreaterThanOrEqualTo(2);
    }
}
