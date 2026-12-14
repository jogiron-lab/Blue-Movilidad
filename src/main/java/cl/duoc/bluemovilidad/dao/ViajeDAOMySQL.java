package cl.duoc.bluemovilidad.dao;

import cl.duoc.bluemovilidad.conexion.ConexionBD;
import cl.duoc.bluemovilidad.model.Bus;
import cl.duoc.bluemovilidad.model.Viaje;
import cl.duoc.bluemovilidad.model.ViajeInterurbano;
import cl.duoc.bluemovilidad.model.ViajeRegional;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL de {@link ViajeDAO} para el esquema relacional normalizado.
 */
public class ViajeDAOMySQL implements ViajeDAO {

    private static final String SQL_LISTAR =
            "SELECT v.id_viaje, v.tipo_viaje, v.origen, v.destino, v.fecha_salida, "
                    + "v.precio_base, v.pasajeros_vendidos, "
                    + "b.id_bus, b.patente, b.modelo, b.capacidad_asientos, b.nombre_conductor, "
                    + "vr.paradas_intermedias, vr.equipaje_extra, "
                    + "vi.kilometros, vi.servicio_cama, vi.incluye_refrigerio "
                    + "FROM viaje v "
                    + "INNER JOIN bus b ON v.id_bus = b.id_bus "
                    + "LEFT JOIN viaje_regional vr ON v.id_viaje = vr.id_viaje "
                    + "LEFT JOIN viaje_interurbano vi ON v.id_viaje = vi.id_viaje "
                    + "ORDER BY v.fecha_salida DESC, v.id_viaje DESC";

    private static final String SQL_INSERT_VIAJE =
            "INSERT INTO viaje (id_bus, tipo_viaje, origen, destino, fecha_salida, precio_base, pasajeros_vendidos) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_REGIONAL =
            "INSERT INTO viaje_regional (id_viaje, paradas_intermedias, equipaje_extra) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_INTERURBANO =
            "INSERT INTO viaje_interurbano (id_viaje, kilometros, servicio_cama, incluye_refrigerio) VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE_VIAJE =
            "UPDATE viaje SET id_bus = ?, origen = ?, destino = ?, fecha_salida = ?, "
                    + "precio_base = ?, pasajeros_vendidos = ? WHERE id_viaje = ?";
    private static final String SQL_UPDATE_REGIONAL =
            "UPDATE viaje_regional SET paradas_intermedias = ?, equipaje_extra = ? WHERE id_viaje = ?";
    private static final String SQL_UPDATE_INTERURBANO =
            "UPDATE viaje_interurbano SET kilometros = ?, servicio_cama = ?, incluye_refrigerio = ? WHERE id_viaje = ?";

    private static final String SQL_DELETE_VIAJE =
            "DELETE FROM viaje WHERE id_viaje = ?";

    @Override
    public List<Viaje> listarTodos() throws PersistenciaException {
        List<Viaje> viajes = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                viajes.add(mapearViaje(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al listar los viajes: " + ex.getMessage(), ex);
        }
        return viajes;
    }

    @Override
    public void insertar(Viaje viaje) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_VIAJE, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, viaje.getBus().getId());
                ps.setString(2, viaje.getTipoViaje());
                ps.setString(3, viaje.getOrigen().trim());
                ps.setString(4, viaje.getDestino().trim());
                ps.setDate(5, Date.valueOf(viaje.getFechaSalida()));
                ps.setDouble(6, viaje.getPrecioBase());
                ps.setInt(7, viaje.getPasajerosVendidos());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el viaje base.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        viaje.setId(keys.getInt(1));
                    } else {
                        throw new PersistenciaException("No se obtuvo el ID generado del viaje.");
                    }
                }
            }

            insertarDetalleSubtipo(conn, viaje);
            conn.commit();
        } catch (SQLException ex) {
            revertir(conn);
            throw new PersistenciaException("Error al guardar el viaje en MySQL: " + ex.getMessage(), ex);
        } catch (PersistenciaException ex) {
            revertir(conn);
            throw ex;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void actualizar(Viaje viaje) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_VIAJE)) {
                ps.setInt(1, viaje.getBus().getId());
                ps.setString(2, viaje.getOrigen().trim());
                ps.setString(3, viaje.getDestino().trim());
                ps.setDate(4, Date.valueOf(viaje.getFechaSalida()));
                ps.setDouble(5, viaje.getPrecioBase());
                ps.setInt(6, viaje.getPasajerosVendidos());
                ps.setInt(7, viaje.getId());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el viaje a actualizar (ID: " + viaje.getId() + ").");
                }
            }

            actualizarDetalleSubtipo(conn, viaje);
            conn.commit();
        } catch (SQLException ex) {
            revertir(conn);
            throw new PersistenciaException("Error al actualizar el viaje en MySQL: " + ex.getMessage(), ex);
        } catch (PersistenciaException ex) {
            revertir(conn);
            throw ex;
        } finally {
            restaurarYCerrar(conn);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_VIAJE)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el viaje a eliminar (ID: " + id + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al eliminar el viaje: " + ex.getMessage(), ex);
        }
    }

    private void insertarDetalleSubtipo(Connection conn, Viaje viaje) throws SQLException, PersistenciaException {
        if (viaje instanceof ViajeRegional regional) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_REGIONAL)) {
                ps.setInt(1, regional.getId());
                ps.setInt(2, regional.getParadasIntermedias());
                ps.setBoolean(3, regional.isEquipajeExtra());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el detalle regional.");
                }
            }
        } else if (viaje instanceof ViajeInterurbano interurbano) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_INTERURBANO)) {
                ps.setInt(1, interurbano.getId());
                ps.setInt(2, interurbano.getKilometros());
                ps.setBoolean(3, interurbano.isServicioCama());
                ps.setBoolean(4, interurbano.isIncluyeRefrigerio());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar el detalle interurbano.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de viaje no soportado.");
        }
    }

    private void actualizarDetalleSubtipo(Connection conn, Viaje viaje) throws SQLException, PersistenciaException {
        if (viaje instanceof ViajeRegional regional) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_REGIONAL)) {
                ps.setInt(1, regional.getParadasIntermedias());
                ps.setBoolean(2, regional.isEquipajeExtra());
                ps.setInt(3, regional.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo actualizar el detalle regional.");
                }
            }
        } else if (viaje instanceof ViajeInterurbano interurbano) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_INTERURBANO)) {
                ps.setInt(1, interurbano.getKilometros());
                ps.setBoolean(2, interurbano.isServicioCama());
                ps.setBoolean(3, interurbano.isIncluyeRefrigerio());
                ps.setInt(4, interurbano.getId());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo actualizar el detalle interurbano.");
                }
            }
        } else {
            throw new PersistenciaException("Tipo de viaje no soportado.");
        }
    }

    private Viaje mapearViaje(ResultSet rs) throws SQLException {
        Bus bus = new Bus(
                rs.getInt("id_bus"),
                rs.getString("patente"),
                rs.getString("modelo"),
                rs.getInt("capacidad_asientos"),
                rs.getString("nombre_conductor")
        );
        int id = rs.getInt("id_viaje");
        String tipo = rs.getString("tipo_viaje");
        String origen = rs.getString("origen");
        String destino = rs.getString("destino");
        LocalDate fechaSalida = rs.getDate("fecha_salida").toLocalDate();
        double precioBase = rs.getDouble("precio_base");
        int pasajeros = rs.getInt("pasajeros_vendidos");

        if ("Regional".equalsIgnoreCase(tipo)) {
            return new ViajeRegional(
                    id, bus, origen, destino, fechaSalida, precioBase, pasajeros,
                    rs.getInt("paradas_intermedias"),
                    rs.getBoolean("equipaje_extra")
            );
        }
        return new ViajeInterurbano(
                id, bus, origen, destino, fechaSalida, precioBase, pasajeros,
                rs.getInt("kilometros"),
                rs.getBoolean("servicio_cama"),
                rs.getBoolean("incluye_refrigerio")
        );
    }

    private void revertir(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Error al revertir transacción: " + ex.getMessage());
            }
        }
    }

    private void restaurarYCerrar(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.err.println("Error al restaurar autoCommit: " + ex.getMessage());
            }
            ConexionBD.cerrarConexion(conn);
        }
    }
}

