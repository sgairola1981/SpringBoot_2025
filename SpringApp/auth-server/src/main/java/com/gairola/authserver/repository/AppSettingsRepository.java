
package com.gairola.authserver.repository;

import com.gairola.authserver.entity.AppSettings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppSettingsRepository
        extends JpaRepository<AppSettings, Long> {

    @Query(value = """
            SELECT *
            FROM (
                SELECT *
                FROM APP_SETTINGS
                ORDER BY ID ASC
            )
            WHERE ROWNUM = 1
            """, nativeQuery = true)
    Optional<AppSettings> findFirstByOrderByIdAsc();

}
