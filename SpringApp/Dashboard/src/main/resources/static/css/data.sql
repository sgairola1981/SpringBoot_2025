CREATE OR REPLACE PACKAGE HR.PKG_LOGIN_RATE_LIMIT AS

    PROCEDURE CHECK_LOGIN
    (
        P_USER_ID       IN  VARCHAR2,
        P_BLOCKED       OUT NUMBER,
        P_RETRY_AFTER   OUT NUMBER
    );

    PROCEDURE RECORD_FAILURE
    (
        P_USER_ID       IN  VARCHAR2,
        P_IP_ADDRESS    IN  VARCHAR2,
        P_BLOCKED       OUT NUMBER,
        P_RETRY_AFTER   OUT NUMBER
    );

    PROCEDURE LOGIN_SUCCESS
    (
        P_USER_ID       IN VARCHAR2
    );

END PKG_LOGIN_RATE_LIMIT;
/
*****************************************************

CREATE OR REPLACE PACKAGE BODY PKG_LOGIN_RATE_LIMIT AS

    C_MAX_ATTEMPTS CONSTANT PLS_INTEGER := 5;
    C_WINDOW_SECONDS CONSTANT PLS_INTEGER := 60;

    PROCEDURE LOCK_USER
    (
        P_USER_ID IN VARCHAR2
    )
IS
        L_USER_ID VARCHAR2(100);
BEGIN
        /*
         * Create the lock row if it does not exist.
         * If another session creates it simultaneously,
         * DUP_VAL_ON_INDEX is handled below.
         */
BEGIN
INSERT INTO T_LOGIN_RATE_USER
(USER_ID)
VALUES
    (UPPER(TRIM(P_USER_ID)));
EXCEPTION
            WHEN DUP_VAL_ON_INDEX THEN
                NULL;
END;

SELECT USER_ID
INTO L_USER_ID
FROM T_LOGIN_RATE_USER
WHERE USER_ID = UPPER(TRIM(P_USER_ID))
    FOR UPDATE;
END LOCK_USER;


    PROCEDURE GET_STATUS
    (
        P_USER_ID       IN  VARCHAR2,
        P_BLOCKED       OUT NUMBER,
        P_RETRY_AFTER   OUT NUMBER
    )
IS
        L_COUNT       NUMBER;
        L_OLDEST      TIMESTAMP;
        L_NOW         TIMESTAMP;
BEGIN
        L_NOW := SYSTIMESTAMP;

SELECT COUNT(*),
       MIN(FAILURE_TIME)
INTO L_COUNT,
    L_OLDEST
FROM T_LOGIN_FAILURE
WHERE USER_ID = UPPER(TRIM(P_USER_ID))
  AND FAILURE_TIME >
      L_NOW - NUMTODSINTERVAL(C_WINDOW_SECONDS, 'SECOND');

IF L_COUNT >= C_MAX_ATTEMPTS THEN

            P_BLOCKED := 1;

            P_RETRY_AFTER :=
                GREATEST(
                    1,
                    CEIL(
                        EXTRACT(DAY FROM
                            ((L_OLDEST +
                              NUMTODSINTERVAL(C_WINDOW_SECONDS, 'SECOND'))
                              - L_NOW)) * 86400
                        +
                        EXTRACT(HOUR FROM
                            ((L_OLDEST +
                              NUMTODSINTERVAL(C_WINDOW_SECONDS, 'SECOND'))
                              - L_NOW)) * 3600
                        +
                        EXTRACT(MINUTE FROM
                            ((L_OLDEST +
                              NUMTODSINTERVAL(C_WINDOW_SECONDS, 'SECOND'))
                              - L_NOW)) * 60
                        +
                        EXTRACT(SECOND FROM
                            ((L_OLDEST +
                              NUMTODSINTERVAL(C_WINDOW_SECONDS, 'SECOND'))
                              - L_NOW))
                    )
                );

ELSE
            P_BLOCKED := 0;
            P_RETRY_AFTER := 0;
END IF;

END GET_STATUS;


    PROCEDURE CHECK_LOGIN
    (
        P_USER_ID       IN  VARCHAR2,
        P_BLOCKED       OUT NUMBER,
        P_RETRY_AFTER   OUT NUMBER
    )
IS
BEGIN
        LOCK_USER(P_USER_ID);

        GET_STATUS(
            P_USER_ID,
            P_BLOCKED,
            P_RETRY_AFTER
        );

END CHECK_LOGIN;


    PROCEDURE RECORD_FAILURE
    (
        P_USER_ID       IN  VARCHAR2,
        P_IP_ADDRESS    IN  VARCHAR2,
        P_BLOCKED       OUT NUMBER,
        P_RETRY_AFTER   OUT NUMBER
    )
IS
BEGIN
        LOCK_USER(P_USER_ID);

INSERT INTO T_LOGIN_FAILURE
(
    USER_ID,
    FAILURE_TIME,
    IP_ADDRESS
)
VALUES
    (
        UPPER(TRIM(P_USER_ID)),
        SYSTIMESTAMP,
        P_IP_ADDRESS
    );

GET_STATUS(
            P_USER_ID,
            P_BLOCKED,
            P_RETRY_AFTER
        );

END RECORD_FAILURE;


    PROCEDURE LOGIN_SUCCESS
    (
        P_USER_ID IN VARCHAR2
    )
IS
BEGIN
        LOCK_USER(P_USER_ID);

DELETE FROM T_LOGIN_FAILURE
WHERE USER_ID = UPPER(TRIM(P_USER_ID));

END LOGIN_SUCCESS;

END PKG_LOGIN_RATE_LIMIT;
/



