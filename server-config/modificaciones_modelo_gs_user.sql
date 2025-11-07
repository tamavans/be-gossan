ALTER TABLE USERS ADD (AUTH_AZURE_ACTIVE_DIRECTORY NUMBER(1) DEFAULT 0 NOT NULL);

-----------------
-- Versión 2.1 --
-----------------

CREATE TABLE VERSIONES
(
  VERSION    VARCHAR2(10 BYTE),
  FEC_DESDE  DATE
);

CREATE UNIQUE INDEX VERSIONES_PK ON VERSIONES (VERSION);

ALTER TABLE VERSIONES ADD (
  CONSTRAINT VERSIONES_PK
  PRIMARY KEY
  (VERSION)
  USING INDEX VERSIONES_PK
  ENABLE VALIDATE);

INSERT INTO GROUP_AUTHORITIES (GROUP_ID, AUTHORITY)
    SELECT G.ID, 'MOSTRAR_VERSIONES'
      FROM GROUPS G
     WHERE     NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     GROUP_ID = G.ID
                           AND AUTHORITY = 'MOSTRAR_VERSIONES')
           AND NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     AUTHORITY = 'MOSTRAR_VERSIONES');

ALTER TABLE USERS ADD (SYSTEM NUMBER (1) DEFAULT 0 NOT NULL);

UPDATE USERS SET SYSTEM = 1 WHERE UPPER(USERNAME) = 'GOSSAN';

INSERT INTO GROUP_AUTHORITIES (GROUP_ID, AUTHORITY)
    SELECT G.ID, 'EDITAR_FECHA_CARGO_PAGO_MANUAL'
      FROM GROUPS G
     WHERE     NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     GROUP_ID = G.ID
                           AND AUTHORITY = 'EDITAR_FECHA_CARGO_PAGO_MANUAL')
			AND NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     AUTHORITY = 'EDITAR_FECHA_CARGO_PAGO_MANUAL');

-- Insertamos en la tabla versiones el número de la nueva versión y fecha de actualización
INSERT INTO VERSIONES (VERSION, FEC_DESDE)
    SELECT '2.1', SYSDATE
      FROM DUAL
     WHERE NOT EXISTS
               (SELECT *
                  FROM VERSIONES
                 WHERE VERSION = '2.1');

-----------------
-- Versión 2.2 --
-----------------

-- Insertamos en la tabla versiones el número de la nueva versión y fecha de actualización
INSERT INTO VERSIONES (VERSION, FEC_DESDE)
    SELECT '2.2', SYSDATE
      FROM DUAL
     WHERE NOT EXISTS
               (SELECT *
                  FROM VERSIONES
                 WHERE VERSION = '2.2');

-----------------
-- Versión 3.0 --
-----------------

-- Insertamos en la tabla versiones el número de la nueva versión y fecha de actualización
INSERT INTO VERSIONES (VERSION, FEC_DESDE)
    SELECT '3.0', SYSDATE
      FROM DUAL
     WHERE NOT EXISTS
               (SELECT *
                  FROM VERSIONES
                 WHERE VERSION = '3.0');

-----------------
-- Versión 3.1 --
-----------------

ALTER TABLE USERS
    ADD (FAILED_ATTEMPTS NUMBER (1) DEFAULT 0 NOT NULL);

ALTER TABLE USERS
    ADD (ACCOUNT_NON_LOCKED NUMBER (1) DEFAULT 1 NOT NULL);

ALTER TABLE USERS
    MODIFY (AUTH_AZURE_ACTIVE_DIRECTORY NOT NULL);

ALTER TABLE USERS
    MODIFY (SYSTEM NOT NULL);

-- Ampliamos tamaño para almacenar los hashs generados por BCrypt
ALTER TABLE USERS MODIFY(PASSWORD VARCHAR2(100 BYTE));

-- El permiso RESET_CLIENTE pasa a llamarse RESET_PASS_CLIENTE
UPDATE GROUP_AUTHORITIES
SET AUTHORITY = 'RESET_PASS_CLIENTE'
WHERE AUTHORITY = 'RESET_CLIENTE';

UPDATE AUTHORITIES
SET AUTHORITY = 'RESET_PASS_CLIENTE'
WHERE AUTHORITY = 'RESET_CLIENTE';

-- Insertamos en todos los grupos el permiso VERIFACTU si no lo tiene asignado ningún grupo.
INSERT INTO GROUP_AUTHORITIES (GROUP_ID, AUTHORITY)
    SELECT G.ID, 'VERIFACTU'
      FROM GROUPS G
     WHERE     NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     GROUP_ID = G.ID
                           AND AUTHORITY = 'VERIFACTU')
           AND NOT EXISTS
                   (SELECT *
                      FROM GROUP_AUTHORITIES
                     WHERE     AUTHORITY = 'VERIFACTU');

-- Insertamos en la tabla versiones el número de la nueva versión y fecha de actualización
INSERT INTO VERSIONES (VERSION, FEC_DESDE)
    SELECT '3.1', SYSDATE
      FROM DUAL
     WHERE NOT EXISTS
               (SELECT *
                  FROM VERSIONES
                 WHERE VERSION = '3.1');
