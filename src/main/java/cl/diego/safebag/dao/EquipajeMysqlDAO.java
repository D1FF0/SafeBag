package cl.diego.safebag.dao;

import cl.diego.safebag.conexion.ConexionBD;
import cl.diego.safebag.model.Cliente;
import cl.diego.safebag.model.Equipaje;
import cl.diego.safebag.model.Especial;
import cl.diego.safebag.model.Maleta;
import cl.diego.safebag.model.Mochila;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipajeMysqlDAO implements EquipajeDAO {

    private static final int MOCHILA = 1;
    private static final int MALETA = 2;
    private static final int ESPECIAL = 3;

    @Override
    public List<Equipaje> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT e.*, c.nombre, c.telefono
                FROM equipaje e
                JOIN cliente c ON c.identificador = e.id_cliente
                ORDER BY e.codigo
                """;

        List<Equipaje> equipajes = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                equipajes.add(leerEquipaje(filas));
            }
        } catch (SQLException e) {
            throw error("cargar los equipajes", e);
        }
        return equipajes;
    }

    @Override
    public void insertar(Equipaje equipaje) throws PersistenciaException
    {
        throw new PersistenciaException("Pendiente");
    }

    @Override
    public void actualizar(Equipaje equipaje) throws PersistenciaException
    {
        throw new PersistenciaException("Pendiente");
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException
    {
        throw new PersistenciaException("Pendiente");
    }

    @Override
    public Optional<Cliente> buscarCliente(String identificador) throws PersistenciaException
    {
        throw new PersistenciaException("Pendiente");
    }

    private Equipaje leerEquipaje(ResultSet fila) throws SQLException
    {
        Cliente cliente = new Cliente(fila.getString("id_cliente"),
                fila.getString("nombre"), fila.getString("Telefono"));

        String codigo = fila.getString("codigo");
        String descripcion = fila.getString("descripcion");
        double peso = fila.getDouble("peso");
        int horas = fila.getInt("horas_custodia");
        String estado = fila.getString("estado");

        return switch (fila.getInt("id_tipo"))
        {
            case MOCHILA -> new Mochila(codigo, descripcion, peso, horas, estado, cliente,
                    fila.getBoolean("tiene_candado"), fila.getInt("compartimentos"));
            case MALETA -> new Maleta(codigo, descripcion, peso, horas, estado, cliente,
                    fila.getString("tamano"), fila.getBoolean("tiene_ruedas"));
            case ESPECIAL -> new Especial(codigo, descripcion, peso, horas, estado, cliente,
                    fila.getString("categoria"), fila.getBoolean("es_fragil"));
            default -> throw new SQLException("Tipo de equipaje fuera del catálogo esperado.");
        };
    }

    private PersistenciaException error(String operacion, SQLException causa)
    {
        String estado = causa.getSQLState() == null ? "" : causa.getSQLState();
        String detalle;
        if(estado.startsWith("08"))
        {
            detalle = "No hay conexion con la base de datos. Verifica que MYSQL esté iniciado en Laragon.";
        }else if (causa.getErrorCode() == 1062)
        {
            detalle = "Ya existe un registro con ese código.";
        }else
        {
            detalle = "Error en la base de datos: " + causa.getMessage();
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + detalle, causa);
    }
}