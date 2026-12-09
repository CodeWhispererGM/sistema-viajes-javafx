-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 09-12-2026 a las 07:34:18
-- Versión del servidor: 10.11.19-MariaDB
-- Versión de PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `sistema_viajes`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `colaboradores`
--

CREATE TABLE `colaboradores` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `sucursal_id` int(11) NOT NULL,
  `distancia_km` decimal(6,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `colaboradores`
--

INSERT INTO `colaboradores` (`id`, `nombre`, `sucursal_id`, `distancia_km`) VALUES
(1, 'Ana Lopez', 1, 18.50),
(2, 'Pedro Garcia', 1, 24.00),
(3, 'Sofia Hernandez', 1, 15.00),
(4, 'Carlos Castro', 1, 45.00),
(5, 'Elena Martinez', 2, 12.00),
(6, 'Jorge Flores', 2, 22.50),
(7, 'Jaime Paz', 2, 50.00),
(8, 'Mike Pineda', 2, 60.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `sucursales`
--

CREATE TABLE `sucursales` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `sucursales`
--

INSERT INTO `sucursales` (`id`, `nombre`) VALUES
(1, 'Sucursal Centro'),
(2, 'Sucursal Megaplaza');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `transportistas`
--

CREATE TABLE `transportistas` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `tarifa_km` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `transportistas`
--

INSERT INTO `transportistas` (`id`, `nombre`, `tarifa_km`) VALUES
(1, 'Carlos Mejia', 25.00),
(2, 'Luis Rivera', 30.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `viajes`
--

CREATE TABLE `viajes` (
  `id` int(11) NOT NULL,
  `sucursal_id` int(11) NOT NULL,
  `transportista_id` int(11) NOT NULL,
  `usuario_registro` varchar(60) NOT NULL,
  `fecha_viaje` date NOT NULL,
  `total_km` decimal(6,2) NOT NULL,
  `total_pagar` decimal(10,2) NOT NULL,
  `fecha_registro` datetime DEFAULT current_timestamp(),
  `estado` varchar(20) NOT NULL DEFAULT 'ACTIVO',
  `motivo_anulacion` varchar(255) DEFAULT NULL,
  `fecha_anulacion` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `viajes`
--

INSERT INTO `viajes` (`id`, `sucursal_id`, `transportista_id`, `usuario_registro`, `fecha_viaje`, `total_km`, `total_pagar`, `fecha_registro`, `estado`, `motivo_anulacion`, `fecha_anulacion`) VALUES
(27, 1, 1, 'usuario_prueba', '2026-12-08', 18.50, 462.50, '2026-12-08 23:35:09', 'ANULADO', 'no se realizo (por: eduar)', '2026-12-08 23:42:36'),
(28, 1, 1, 'gmartinez', '2026-12-08', 45.00, 1125.00, '2026-12-08 23:38:18', 'ACTIVO', NULL, NULL),
(29, 1, 1, 'eduar', '2026-12-08', 18.50, 462.50, '2026-12-08 23:43:46', 'ACTIVO', NULL, NULL),
(30, 1, 1, 'eduar', '2026-12-08', 24.00, 600.00, '2026-12-08 23:51:18', 'ACTIVO', NULL, NULL),
(31, 2, 2, 'eduar', '2026-12-08', 60.00, 1800.00, '2026-12-08 23:52:14', 'ACTIVO', NULL, NULL),
(32, 2, 2, 'eduar', '2026-12-08', 62.00, 1860.00, '2026-12-08 23:53:44', 'ACTIVO', NULL, NULL),
(33, 1, 1, 'eduar', '2026-12-08', 15.00, 375.00, '2026-12-08 23:57:34', 'ACTIVO', NULL, NULL),
(34, 2, 1, 'eduar', '2026-12-08', 22.50, 562.50, '2026-12-08 23:57:46', 'ANULADO', 'dfgf (por: eduar)', '2026-12-08 23:58:31'),
(35, 2, 2, 'eduar', '2026-12-08', 22.50, 675.00, '2026-12-08 23:59:57', 'ACTIVO', NULL, NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `viaje_detalle`
--

CREATE TABLE `viaje_detalle` (
  `id` int(11) NOT NULL,
  `viaje_id` int(11) NOT NULL,
  `colaborador_id` int(11) NOT NULL,
  `distancia_km` decimal(6,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `viaje_detalle`
--

INSERT INTO `viaje_detalle` (`id`, `viaje_id`, `colaborador_id`, `distancia_km`) VALUES
(37, 27, 1, 18.50),
(38, 28, 4, 45.00),
(39, 29, 1, 18.50),
(40, 30, 2, 24.00),
(41, 31, 8, 60.00),
(42, 32, 5, 12.00),
(43, 32, 7, 50.00),
(44, 33, 3, 15.00),
(45, 34, 6, 22.50),
(46, 35, 6, 22.50);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `colaboradores`
--
ALTER TABLE `colaboradores`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sucursal_id` (`sucursal_id`);

--
-- Indices de la tabla `sucursales`
--
ALTER TABLE `sucursales`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `transportistas`
--
ALTER TABLE `transportistas`
  ADD PRIMARY KEY (`id`);

--
-- Indices de la tabla `viajes`
--
ALTER TABLE `viajes`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sucursal_id` (`sucursal_id`),
  ADD KEY `transportista_id` (`transportista_id`);

--
-- Indices de la tabla `viaje_detalle`
--
ALTER TABLE `viaje_detalle`
  ADD PRIMARY KEY (`id`),
  ADD KEY `viaje_id` (`viaje_id`),
  ADD KEY `colaborador_id` (`colaborador_id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `colaboradores`
--
ALTER TABLE `colaboradores`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de la tabla `sucursales`
--
ALTER TABLE `sucursales`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `transportistas`
--
ALTER TABLE `transportistas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `viajes`
--
ALTER TABLE `viajes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=43;

--
-- AUTO_INCREMENT de la tabla `viaje_detalle`
--
ALTER TABLE `viaje_detalle`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `colaboradores`
--
ALTER TABLE `colaboradores`
  ADD CONSTRAINT `colaboradores_ibfk_1` FOREIGN KEY (`sucursal_id`) REFERENCES `sucursales` (`id`);

--
-- Filtros para la tabla `viajes`
--
ALTER TABLE `viajes`
  ADD CONSTRAINT `viajes_ibfk_1` FOREIGN KEY (`sucursal_id`) REFERENCES `sucursales` (`id`),
  ADD CONSTRAINT `viajes_ibfk_2` FOREIGN KEY (`transportista_id`) REFERENCES `transportistas` (`id`);

--
-- Filtros para la tabla `viaje_detalle`
--
ALTER TABLE `viaje_detalle`
  ADD CONSTRAINT `viaje_detalle_ibfk_1` FOREIGN KEY (`viaje_id`) REFERENCES `viajes` (`id`),
  ADD CONSTRAINT `viaje_detalle_ibfk_2` FOREIGN KEY (`colaborador_id`) REFERENCES `colaboradores` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
