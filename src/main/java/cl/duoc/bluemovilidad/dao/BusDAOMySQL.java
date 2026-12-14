package cl.duoc.bluemovilidad.dao;

import cl.duoc.bluemovilidad.conexion.ConexionBD;
import cl.duoc.bluemovilidad.model.Bus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación MySQL de {@link BusDAO} mediante sentencias parametrizadas.
 */
public class BusDAOMySQL implements BusDAO {

    private static final String SQL_LISTAR =
            "SELECT id_bus, patente, modelo, capacidad_asientos, nombre_conductor FROM bus ORDER BY patente ASC";
    private static final String SQL_BUSCAR_ID =
            "SELECT id_bus, patente, modelo, capacidad_asientos, nombre_conductor FROM bus WHERE id_bus = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO bus (patente, modelo, capacidad_asientos, nombre_conductor) VALUES (?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE bus SET patente = ?, modelo = ?, capacidad_asientos = ?, nombre_conductor = ? WHERE id_bus = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM bus WHERE id_bus = ?";

    @Override
    public List<Bus> listarTodos() throws PersistenciaException {
        List<Bus> buses = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                buses.add(mapearBus(rs));
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al listar buses: " + ex.getMessage(), ex);
        }
        return buses;
    }

    @Override
    public Bus buscarPorId(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_BUSCAR_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearBus(rs);
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al buscar bus por ID: " + ex.getMessage(), ex);
        }
        return null;
    }

    @Override
    public void insertar(Bus bus) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, bus.getPatente().trim().toUpperCase());
            ps.setString(2, bus.getModelo().trim());
            ps.setInt(3, bus.getCapacidadAsientos());
            ps.setString(4, bus.getNombreConductor().trim());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el bus (0 filas afectadas).");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    bus.setId(keys.getInt(1));
                }
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al registrar bus (verifique que la patente no esté repetida): " + ex.getMessage(), ex);
        }
    }

    @Override
    public void actualizar(Bus bus) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, bus.getPatente().trim().toUpperCase());
            ps.setString(2, bus.getModelo().trim());
            ps.setInt(3, bus.getCapacidadAsientos());
            ps.setString(4, bus.getNombreConductor().trim());
            ps.setInt(5, bus.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el bus a actualizar (ID: " + bus.getId() + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("Error al actualizar bus: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el bus a eliminar (ID: " + id + ").");
            }
        } catch (SQLException ex) {
            throw new PersistenciaException("No se puede eliminar el bus porque tiene viajes asignados.", ex);
        }
    }

    private Bus mapearBus(ResultSet rs) throws SQLException {
        return new Bus(
                rs.getInt("id_bus"),
                rs.getString("patente"),
                rs.getString("modelo"),
                rs.getInt("capacidad_asientos"),
                rs.getString("nombre_conductor")
        );
    }
}

