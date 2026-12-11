DROP DATABASE IF EXISTS arenahub_db;
CREATE DATABASE arenahub_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
USE arenahub_db;

CREATE TABLE jugadores (
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    nickname        VARCHAR(30)  NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_jugadores PRIMARY KEY (rut),
    CONSTRAINT ck_jugadores_rut CHECK (REGEXP_LIKE(rut, '^[0-9]{7,8}-[0-9K]$', 'c')),
    CONSTRAINT ck_jugadores_nombre CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
    CONSTRAINT ck_jugadores_nickname CHECK (CHAR_LENGTH(TRIM(nickname)) > 0),
    CONSTRAINT ck_jugadores_telefono CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
) ENGINE = InnoDB;

CREATE TABLE torneos (
    codigo                  VARCHAR(10)  NOT NULL,
    tipo_torneo             VARCHAR(10)  NOT NULL,
    nombre                  VARCHAR(100) NOT NULL,
    videojuego              VARCHAR(20)  NOT NULL,
    anio_realizacion        INT          NOT NULL,
    cantidad_rondas         INT          NOT NULL,
    estado                  VARCHAR(15)  NOT NULL DEFAULT 'PROGRAMADO',
    rut_jugador             VARCHAR(12)  NOT NULL,

    elo_minimo              INT          NULL,
    modalidad_desempate     VARCHAR(20)  NULL,
    integrantes_titulares   INT          NULL,
    formato_llave           VARCHAR(20)  NULL,
    duracion_maxima_minutos INT          NULL,
    servidor_regional       VARCHAR(5)   NULL,

    CONSTRAINT pk_torneos PRIMARY KEY (codigo),
    CONSTRAINT fk_torneos_jugador FOREIGN KEY (rut_jugador)
        REFERENCES jugadores (rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_torneos_tipo CHECK (tipo_torneo IN ('INDIVIDUAL', 'EQUIPOS', 'RELAMPAGO')),
    CONSTRAINT ck_torneos_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_torneos_videojuego CHECK (videojuego IN
        ('VALORANT', 'LEAGUE_OF_LEGENDS', 'COUNTER_STRIKE_2', 'ROCKET_LEAGUE')),
    CONSTRAINT ck_torneos_anio CHECK (anio_realizacion BETWEEN 2020 AND 2026),
    CONSTRAINT ck_torneos_rondas CHECK (cantidad_rondas BETWEEN 1 AND 15),
    CONSTRAINT ck_torneos_estado CHECK (estado IN
        ('PROGRAMADO', 'EN_INSCRIPCION', 'EN_CURSO', 'FINALIZADO')),

    CONSTRAINT ck_torneos_codigo CHECK (
        (tipo_torneo IN ('INDIVIDUAL', 'EQUIPOS') AND REGEXP_LIKE(codigo, '^[A-Z]{3}[0-9]{3}$', 'c'))
        OR (tipo_torneo = 'RELAMPAGO' AND REGEXP_LIKE(codigo, '^[A-Z]{2}[0-9]{4}$', 'c'))
    ),

    CONSTRAINT ck_torneos_individual CHECK (
        tipo_torneo <> 'INDIVIDUAL'
        OR (elo_minimo IS NOT NULL AND elo_minimo BETWEEN 0 AND 3000
            AND modalidad_desempate IN ('MUERTE_SUBITA', 'DIFERENCIA_PUNTOS', 'TIEMPO')
            AND integrantes_titulares IS NULL AND formato_llave IS NULL
            AND duracion_maxima_minutos IS NULL AND servidor_regional IS NULL)
    ),
    CONSTRAINT ck_torneos_equipos CHECK (
        tipo_torneo <> 'EQUIPOS'
        OR (integrantes_titulares IS NOT NULL AND integrantes_titulares BETWEEN 5 AND 7
            AND formato_llave IN ('ELIMINACION_DIRECTA', 'DOBLE_ELIMINACION', 'FASE_GRUPOS')
            AND elo_minimo IS NULL AND modalidad_desempate IS NULL
            AND duracion_maxima_minutos IS NULL AND servidor_regional IS NULL)
    ),
    CONSTRAINT ck_torneos_relampago CHECK (
        tipo_torneo <> 'RELAMPAGO'
        OR (duracion_maxima_minutos IS NOT NULL AND duracion_maxima_minutos BETWEEN 10 AND 45
            AND servidor_regional IN ('LAS', 'LAN', 'BR')
            AND elo_minimo IS NULL AND modalidad_desempate IS NULL
            AND integrantes_titulares IS NULL AND formato_llave IS NULL)
    )
) ENGINE = InnoDB;

CREATE INDEX idx_torneos_jugador ON torneos (rut_jugador);
CREATE INDEX idx_torneos_estado ON torneos (estado);
CREATE INDEX idx_torneos_tipo_estado ON torneos (tipo_torneo, estado);

INSERT INTO jugadores (rut, nombre_completo, nickname, telefono) VALUES
    ('12345678-5', 'Matías González Rojas',  'Shadow',   '912345678'),
    ('18765432-7', 'Camila Fuentes Soto',    'ValkyrieC', '987654321'),
    ('20456789-1', 'Benjamín Pizarro Díaz',  'Pizza',    '955512345'),
    ('15987654-3', 'Javiera Muñoz Araya',    'NovaJ',    '944433221'),
    ('9876543-3',  'Sebastián Contreras Vera', 'ContraS', '933322110');

INSERT INTO torneos (codigo, tipo_torneo, nombre, videojuego, anio_realizacion, cantidad_rondas,
                     estado, rut_jugador, elo_minimo, modalidad_desempate) VALUES
    ('VAL101', 'INDIVIDUAL', 'Duelo de Radiantes', 'VALORANT', 2025, 5, 'EN_CURSO', '12345678-5', 1800, 'MUERTE_SUBITA'),
    ('CSG102', 'INDIVIDUAL', 'Aim Masters 1v1', 'COUNTER_STRIKE_2', 2026, 3, 'PROGRAMADO', '18765432-7', 1200, 'DIFERENCIA_PUNTOS'),
    ('RKT103', 'INDIVIDUAL', 'Rocket Duel Cup', 'ROCKET_LEAGUE', 2024, 4, 'FINALIZADO', '18765432-7', 900, 'TIEMPO');

INSERT INTO torneos (codigo, tipo_torneo, nombre, videojuego, anio_realizacion, cantidad_rondas,
                     estado, rut_jugador, integrantes_titulares, formato_llave) VALUES
    ('LOL204', 'EQUIPOS', 'Copa Invocadores del Sur', 'LEAGUE_OF_LEGENDS', 2026, 7, 'EN_INSCRIPCION', '12345678-5', 5, 'FASE_GRUPOS'),
    ('VAL205', 'EQUIPOS', 'Liga Universitaria Valorant', 'VALORANT', 2025, 9, 'EN_CURSO', '18765432-7', 5, 'DOBLE_ELIMINACION'),
    ('CSG206', 'EQUIPOS', 'Clásico CS2 Santiago', 'COUNTER_STRIKE_2', 2023, 6, 'FINALIZADO', '20456789-1', 6, 'ELIMINACION_DIRECTA');

INSERT INTO torneos (codigo, tipo_torneo, nombre, videojuego, anio_realizacion, cantidad_rondas,
                     estado, rut_jugador, duracion_maxima_minutos, servidor_regional) VALUES
    ('RL2026', 'RELAMPAGO', 'Blitz Rocket Night', 'ROCKET_LEAGUE', 2026, 3, 'EN_INSCRIPCION', '12345678-5', 20, 'LAS'),
    ('VL2025', 'RELAMPAGO', 'Blitz Valorant Express', 'VALORANT', 2025, 5, 'PROGRAMADO', '20456789-1', 30, 'LAN'),
    ('LL2024', 'RELAMPAGO', 'Blitz Rift Sprint', 'LEAGUE_OF_LEGENDS', 2024, 4, 'FINALIZADO', '20456789-1', 15, 'BR');
