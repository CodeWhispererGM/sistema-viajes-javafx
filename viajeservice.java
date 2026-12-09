package sistemaviajes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class viajeservice {

    private static final BigDecimal LIMITE_KM = new BigDecimal("100.00");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public viajeservice() {
        asegurarEstructuraAuditoria();
    }

    private void asegurarEstructuraAuditoria() {
        Connection cn = conexion.conectar();
        if (cn == null) {
            return;
        }
        try {
            agregarColumnaSiNoExiste(cn, "viajes", "fecha_registro", "DATETIME DEFAULT CURRENT_TIMESTAMP");
            agregarColumnaSiNoExiste(cn, "viajes", "estado", "VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'");
            agregarColumnaSiNoExiste(cn, "viajes", "motivo_anulacion", "VARCHAR(255) NULL");
            agregarColumnaSiNoExiste(cn, "viajes", "fecha_anulacion", "DATETIME NULL");
        } catch (SQLException e) {
            System.out.println("Aviso estructura auditoria: " + e.getMessage());
        } finally {
            cerrarConexion(cn);
        }
    }

    private void agregarColumnaSiNoExiste(Connection cn, String tabla, String columna, String definicion) throws SQLException {
        DatabaseMetaData meta = cn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, tabla, columna)) {
            if (!rs.next()) {
                String sql = "ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion;
                try (Statement st = cn.createStatement()) {
                    st.executeUpdate(sql);
                }
            }
        }
    }

    public boolean verificarConexion() {
        Connection cn = conexion.conectar();
        if (cn == null) {
            return false;
        }
        cerrarConexion(cn);
        return true;
    }

    public List<sucursal> listarSucursales() {
        List<sucursal> lista = new ArrayList<>();
        Connection cn = conexion.conectar();
        if (cn == null) {
            return lista;
        }

        String sql = "SELECT id, nombre FROM sucursales ORDER BY nombre ASC";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new sucursal(
                        rs.getInt("id"),
                        rs.getString("nombre")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar sucursales: " + e.getMessage());
        } finally {
            cerrarConexion(cn);
        }
        return lista;
    }

    public List<transportista> listarTransportistas() {
        List<transportista> lista = new ArrayList<>();
        Connection cn = conexion.conectar();
        if (cn == null) {
            return lista;
        }

        String sql = "SELECT id, nombre, tarifa_km FROM transportistas ORDER BY nombre ASC";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new transportista(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("tarifa_km")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar transportistas: " + e.getMessage());
        } finally {
            cerrarConexion(cn);
        }
        return lista;
    }

    public List<colaborador> listarColaboradoresPorSucursal(int sucursalId) {
        List<colaborador> lista = new ArrayList<>();
        Connection cn = conexion.conectar();
        if (cn == null) {
            return lista;
        }

        String sql = "SELECT id, nombre, sucursal_id, distancia_km FROM colaboradores WHERE sucursal_id = ? ORDER BY nombre ASC";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, sucursalId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new colaborador(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("sucursal_id"),
                            rs.getBigDecimal("distancia_km")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar colaboradores: " + e.getMessage());
        } finally {
            cerrarConexion(cn);
        }
        return lista;
    }

    private colaborador obtenerColaboradorOficial(Connection cn, int colaboradorId) throws SQLException {
        String sql = "SELECT id, nombre, sucursal_id, distancia_km FROM colaboradores WHERE id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, colaboradorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new colaborador(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("sucursal_id"),
                            rs.getBigDecimal("distancia_km")
                    );
                }
            }
        }
        return null;
    }

    public boolean yaViajoHoy(Connection cn, int colaboradorId) throws SQLException {
        String sql = "SELECT COUNT(*) "
                   + "FROM viaje_detalle vd "
                   + "INNER JOIN viajes v ON vd.viaje_id = v.id "
                   + "WHERE vd.colaborador_id = ? "
                   + "AND v.fecha_viaje = CURDATE() "
                   + "AND COALESCE(v.estado, 'ACTIVO') = 'ACTIVO'";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, colaboradorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean yaViajoHoy(int colaboradorId) {
        Connection cn = conexion.conectar();
        if (cn == null) {
            return false;
        }
        try {
            return yaViajoHoy(cn, colaboradorId);
        } catch (SQLException e) {
            System.out.println("Error al verificar viaje de hoy: " + e.getMessage());
            return false;
        } finally {
            cerrarConexion(cn);
        }
    }

    public List<viajeregistro> listarViajesHoy() {
        List<viajeregistro> lista = new ArrayList<>();
        Connection cn = conexion.conectar();
        if (cn == null) {
            return lista;
        }

        String sql = "SELECT v.id, "
                   + "DATE_FORMAT(COALESCE(v.fecha_registro, NOW()), '%H:%i:%s') AS hora_reg, "
                   + "s.nombre AS sucursal_nombre, "
                   + "t.nombre AS transportista_nombre, "
                   + "(SELECT COUNT(*) FROM viaje_detalle vd WHERE vd.viaje_id = v.id) AS total_colab, "
                   + "v.total_km, v.total_pagar, v.usuario_registro, "
                   + "COALESCE(v.estado, 'ACTIVO') AS estado, "
                   + "v.motivo_anulacion "
                   + "FROM viajes v "
                   + "INNER JOIN sucursales s ON v.sucursal_id = s.id "
                   + "INNER JOIN transportistas t ON v.transportista_id = t.id "
                   + "WHERE v.fecha_viaje = CURDATE() "
                   + "ORDER BY v.id DESC";

        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new viajeregistro(
                        rs.getInt("id"),
                        rs.getString("hora_reg"),
                        rs.getString("sucursal_nombre"),
                        rs.getString("transportista_nombre"),
                        rs.getInt("total_colab"),
                        rs.getBigDecimal("total_km"),
                        rs.getBigDecimal("total_pagar"),
                        rs.getString("usuario_registro"),
                        rs.getString("estado"),
                        rs.getString("motivo_anulacion")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error al listar viajes del dia: " + e.getMessage());
        } finally {
            cerrarConexion(cn);
        }
        return lista;
    }

    public String anularViaje(int viajeId, String motivo, String usuarioAnula) {
        if (motivo == null || motivo.trim().isEmpty()) {
            return "Error de validación: debe ingresar un motivo para anular el viaje.";
        }

        Connection cn = conexion.conectar();
        if (cn == null) {
            return "Error de conexión: no se pudo conectar con MySQL. Verifique el servidor e intente de nuevo.";
        }

        String sqlCheck = "SELECT COALESCE(estado, 'ACTIVO') AS estado FROM viajes WHERE id = ?";
        String sqlUpdate = "UPDATE viajes SET estado = 'ANULADO', motivo_anulacion = ?, fecha_anulacion = NOW() WHERE id = ?";

        try {
            try (PreparedStatement psCheck = cn.prepareStatement(sqlCheck)) {
                psCheck.setInt(1, viajeId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) {
                        return "Error de validación: el viaje #" + viajeId + " no existe.";
                    }
                    if ("ANULADO".equalsIgnoreCase(rs.getString("estado"))) {
                        return "Error de validación: el viaje #" + viajeId + " ya se encuentra anulado.";
                    }
                }
            }

            String textoMotivo = motivo.trim() + " (por: " + (usuarioAnula != null ? usuarioAnula.trim() : "sistema") + ")";
            try (PreparedStatement psUpd = cn.prepareStatement(sqlUpdate)) {
                psUpd.setString(1, textoMotivo);
                psUpd.setInt(2, viajeId);
                psUpd.executeUpdate();
            }

            return "OK: Viaje #" + viajeId + " anulado correctamente. Los colaboradores quedaron habilitados nuevamente.";
        } catch (SQLException e) {
            return "Error de conexión: fallo en base de datos al anular el viaje (" + e.getMessage() + ").";
        } finally {
            cerrarConexion(cn);
        }
    }

    public String registrarViaje(sucursal suc, transportista trans, List<colaborador> seleccionados, String usuarioRegistro) {
        if (suc == null) {
            return "Error de validación: debe seleccionar una sucursal.";
        }
        if (trans == null) {
            return "Error de validación: debe seleccionar un transportista.";
        }
        if (seleccionados == null || seleccionados.isEmpty()) {
            return "Error de validación: debe seleccionar al menos un colaborador.";
        }
        if (usuarioRegistro == null || usuarioRegistro.trim().isEmpty()) {
            return "Error de validación: no hay un usuario activo en sesión.";
        }

        Connection cn = conexion.conectar();
        if (cn == null) {
            return "Error de conexión: no hay comunicación con la base de datos MySQL. Verifique Xampp/Wamp y reintente.";
        }

        try {
            cn.setAutoCommit(false);

            Map<Integer, colaborador> colaboradoresOficiales = new LinkedHashMap<>();
            BigDecimal totalKm = BigDecimal.ZERO;

            for (colaborador c : seleccionados) {
                if (c == null) {
                    continue;
                }
                if (colaboradoresOficiales.containsKey(c.getId())) {
                    cn.rollback();
                    return "Error de validación: no se puede repetir el colaborador con ID " + c.getId() + " en el mismo viaje.";
                }

                colaborador oficial = obtenerColaboradorOficial(cn, c.getId());
                if (oficial == null) {
                    cn.rollback();
                    return "Error de validación: el colaborador con ID " + c.getId() + " no existe en la base de datos.";
                }
                if (oficial.getSucursalId() != suc.getId()) {
                    cn.rollback();
                    return "Error de validación: el colaborador " + oficial.getNombre() + " no pertenece a la sucursal seleccionada.";
                }
                if (oficial.getDistanciaKm() == null || oficial.getDistanciaKm().compareTo(BigDecimal.ZERO) < 0) {
                    cn.rollback();
                    return "Error de validación: distancia inválida configurada para " + oficial.getNombre() + ".";
                }

                if (yaViajoHoy(cn, oficial.getId())) {
                    cn.rollback();
                    return "Error de validación: el colaborador " + oficial.getNombre() + " ya realizó un viaje activo hoy.";
                }

                colaboradoresOficiales.put(oficial.getId(), oficial);
                totalKm = totalKm.add(oficial.getDistanciaKm());
            }

            if (colaboradoresOficiales.isEmpty()) {
                cn.rollback();
                return "Error de validación: debe seleccionar al menos un colaborador válido.";
            }

            totalKm = totalKm.setScale(2, RoundingMode.HALF_UP);
            if (totalKm.compareTo(LIMITE_KM) > 0) {
                cn.rollback();
                return "Error de validación: la suma de kilómetros (" + totalKm.toPlainString() + " km) supera el límite permitido de 100.00 km.";
            }

            BigDecimal totalPagar = totalKm.multiply(trans.getTarifaKm()).setScale(2, RoundingMode.HALF_UP);
            String fechaHoraExacta = LocalDateTime.now().format(FMT_FECHA_HORA);

            String sqlViaje = "INSERT INTO viajes (sucursal_id, transportista_id, usuario_registro, fecha_viaje, fecha_registro, total_km, total_pagar, estado) "
                            + "VALUES (?, ?, ?, CURDATE(), NOW(), ?, ?, 'ACTIVO')";

            int viajeIdGenerado = -1;
            try (PreparedStatement psViaje = cn.prepareStatement(sqlViaje, Statement.RETURN_GENERATED_KEYS)) {
                psViaje.setInt(1, suc.getId());
                psViaje.setInt(2, trans.getId());
                psViaje.setString(3, usuarioRegistro.trim());
                psViaje.setBigDecimal(4, totalKm);
                psViaje.setBigDecimal(5, totalPagar);
                psViaje.executeUpdate();

                try (ResultSet keys = psViaje.getGeneratedKeys()) {
                    if (keys.next()) {
                        viajeIdGenerado = keys.getInt(1);
                    }
                }
            }

            if (viajeIdGenerado <= 0) {
                cn.rollback();
                return "Error de conexión: no se pudo obtener el ID generado del viaje.";
            }

            String sqlDetalle = "INSERT INTO viaje_detalle (viaje_id, colaborador_id, distancia_km) VALUES (?, ?, ?)";
            try (PreparedStatement psDetalle = cn.prepareStatement(sqlDetalle)) {
                for (colaborador oficial : colaboradoresOficiales.values()) {
                    psDetalle.setInt(1, viajeIdGenerado);
                    psDetalle.setInt(2, oficial.getId());
                    psDetalle.setBigDecimal(3, oficial.getDistanciaKm().setScale(2, RoundingMode.HALF_UP));
                    psDetalle.addBatch();
                }
                psDetalle.executeBatch();
            }

            cn.commit();
            return "Viaje #" + viajeIdGenerado + " registrado con éxito | Sucursal: " + suc.getNombre()
                    + " | Transportista: " + trans.getNombre()
                    + " | Colaboradores: " + colaboradoresOficiales.size()
                    + " | Total km: " + totalKm.toPlainString()
                    + " | Total a pagar: L " + totalPagar.toPlainString()
                    + " | Fecha y hora: " + fechaHoraExacta
                    + " | Usuario: " + usuarioRegistro.trim();

        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                System.out.println("Error en rollback: " + ex.getMessage());
            }
            return "Error de conexión: problema en base de datos al registrar el viaje (" + e.getMessage() + ").";
        } finally {
            try {
                cn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Error al restaurar autocommit: " + e.getMessage());
            }
            cerrarConexion(cn);
        }
    }

    private void cerrarConexion(Connection cn) {
        if (cn != null) {
            try {
                cn.close();
            } catch (SQLException e) {
                System.out.println("Error al cerrar conexion: " + e.getMessage());
            }
        }
    }
}