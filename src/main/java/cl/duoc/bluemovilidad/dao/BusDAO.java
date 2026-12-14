package cl.duoc.bluemovilidad.dao;

import cl.duoc.bluemovilidad.model.Bus;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad {@link Bus}.
 */
public interface BusDAO {

    List<Bus> listarTodos() throws PersistenciaException;

    Bus buscarPorId(int id) throws PersistenciaException;

    void insertar(Bus bus) throws PersistenciaException;

    void actualizar(Bus bus) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}

