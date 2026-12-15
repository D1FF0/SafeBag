package cl.diego.safebag.repository;

import cl.diego.safebag.dao.EquipajeDAO;
import cl.diego.safebag.dao.PersistenciaException;
import cl.diego.safebag.model.Cliente;
import cl.diego.safebag.model.Equipaje;

import java.util.List;
import java.util.Optional;

public class EquipajeRepository {

    private final EquipajeDAO dao;

    public EquipajeRepository(EquipajeDAO dao) {
        this.dao = dao;
    }

    public List<Equipaje> listarTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public void registrar(Equipaje equipaje) throws PersistenciaException {
        dao.insertar(equipaje);
    }

    public void actualizar(Equipaje equipaje) throws PersistenciaException {
        dao.actualizar(equipaje);
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
    }

    public Optional<Cliente> buscarCliente(String identificador) throws PersistenciaException {
        return dao.buscarCliente(identificador);
    }
}