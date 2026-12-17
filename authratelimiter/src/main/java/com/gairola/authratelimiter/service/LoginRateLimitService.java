package com.gairola.authratelimiter.service;


import com.gairola.authratelimiter.dto.LoginRateStatus;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.CallableStatement;
import java.sql.Types;

@Service
public class LoginRateLimitService {

    private final JdbcTemplate jdbcTemplate;

    public LoginRateLimitService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public LoginRateStatus checkLogin(String userId) {

        return jdbcTemplate.execute((CallableStatementCreator) connection -> {

            CallableStatement cs = connection.prepareCall(
                    "{ call PKG_LOGIN_RATE_LIMIT.CHECK_LOGIN(?, ?, ?) }"
            );

            cs.setString(1, normalize(userId));
            cs.registerOutParameter(2, Types.NUMERIC);
            cs.registerOutParameter(3, Types.NUMERIC);

            return cs;

        }, (CallableStatementCallback<LoginRateStatus>) cs -> {

            cs.execute();

            int blocked = cs.getInt(2);
            int retryAfter = cs.getInt(3);

            return new LoginRateStatus(
                    blocked == 1,
                    retryAfter
            );
        });
    }

    @Transactional
    public LoginRateStatus recordFailure(
            String userId,
            String ipAddress) {

        return jdbcTemplate.execute((CallableStatementCreator) connection -> {

            CallableStatement cs = connection.prepareCall(
                    "{ call PKG_LOGIN_RATE_LIMIT.RECORD_FAILURE(?, ?, ?, ?) }"
            );

            cs.setString(1, normalize(userId));
            cs.setString(2, ipAddress);
            cs.registerOutParameter(3, Types.NUMERIC);
            cs.registerOutParameter(4, Types.NUMERIC);

            return cs;

        }, (CallableStatementCallback<LoginRateStatus>) cs -> {

            cs.execute();

            int blocked = cs.getInt(3);
            int retryAfter = cs.getInt(4);

            return new LoginRateStatus(
                    blocked == 1,
                    retryAfter
            );
        });
    }

    @Transactional
    public void loginSuccess(String userId) {

        jdbcTemplate.execute((CallableStatementCreator) connection -> {

            CallableStatement cs = connection.prepareCall(
                    "{ call PKG_LOGIN_RATE_LIMIT.LOGIN_SUCCESS(?) }"
            );

            cs.setString(1, normalize(userId));

            return cs;

        }, (CallableStatementCallback<Void>) cs -> {
            cs.execute();
            return null;
        });
    }

    private String normalize(String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        return userId.trim().toUpperCase();
    }
}
