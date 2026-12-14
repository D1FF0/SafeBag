package cl.diego.safebag.dao;

import cl.diego.safebag.model.Cliente;
import cl.diego.safebag.model.Equipaje;

import java.util.List;
import java.util.Optional;

public interface EquipajeDAO
{
    List<Equipaje> obtenerTodos() throws PersistenciaException;

    void insertar(Equipaje equipaje) throws PersistenciaException;

    void actualizar(Equipaje equipaje) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;

    Optional<Cliente> buscarCliente(String identificador) throws PersistenciaException;
}
