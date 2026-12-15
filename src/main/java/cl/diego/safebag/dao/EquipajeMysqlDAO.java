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
        String sql = """
                INSERT INTO equipaje (id_tipo, id_cliente, descripcion, peso, horas_custodia, estado,
                                      tiene_candado, compartimentos, tamano, tiene_ruedas,
                                      categoria, es_fragil, codigo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try
        {
            guardar(sql, equipaje);
        }catch (SQLException e)
        {
            throw error("registrar el equipaje", e);
        }
    }

    private int guardar(String sqlEquipaje, Equipaje equipaje) throws SQLException
    {
        try (Connection conexion = ConexionBD.getConnection())
        {
            conexion.setAutoCommit(false);
            try(PreparedStatement sentencia = conexion.prepareStatement(sqlEquipaje))
            {
                guardarCliente(conexion, equipaje.getCliente());
                asignarDatos(sentencia, equipaje);
                int filas = sentencia.executeUpdate();
                if(filas > 0)
                {
                    conexion.commit();
                }else
                {
                    conexion.rollback();
                }
                return filas;
            }catch (SQLException e)
            {
                conexion.rollback();
                throw e;
            }
        }
    }

    private void guardarCliente(Connection conexion, Cliente cliente) throws SQLException
    {
        String sql = """
                INSERT INTO cliente (identificador, nombre, telefono)
                VALUES (?,?,?)
                ON DUPLICATE KEY UPDATE nombre = ?, telefono = ?
                """;

        try (PreparedStatement sentencia = conexion.prepareStatement(sql))
        {
            sentencia.setString(1, cliente.getIdentificador());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getTelefono());
            sentencia.setString(4, cliente.getNombre());
            sentencia.setString(5, cliente.getTelefono());
            sentencia.executeUpdate();
        }
    }

    private void asignarDatos(PreparedStatement sentencia, Equipaje equipaje) throws SQLException
    {
        sentencia.setString(2, equipaje.getCliente().getIdentificador());
        sentencia.setString(3, equipaje.getDescripcion());
        sentencia.setDouble(4, equipaje.getPeso());
        sentencia.setInt(5, equipaje.getHorasCustodia());
        sentencia.setString(6, equipaje.getEstado());

        sentencia.setNull(7, Types.BOOLEAN);
        sentencia.setNull(8, Types.INTEGER);
        sentencia.setNull(9, Types.VARCHAR);
        sentencia.setNull(10,Types.BOOLEAN);
        sentencia.setNull(11,Types.VARCHAR);
        sentencia.setNull(12,Types.BOOLEAN);
        sentencia.setString(13, equipaje.getCodigo());

        if(equipaje instanceof Mochila mochila)
        {
            sentencia.setInt(1, MOCHILA);
            sentencia.setBoolean(7, mochila.isTieneCandado());
            sentencia.setInt(8, mochila.getCompartimentos());
        } else if (equipaje instanceof Maleta maleta)
        {
            sentencia.setInt(1, MALETA);
            sentencia.setString(9, maleta.getTamano());
            sentencia.setBoolean(10, maleta.isTieneRuedas());
        } else if (equipaje instanceof Especial especial)
        {
            sentencia.setInt(1, ESPECIAL);
            sentencia.setString(11, especial.getCategoria());
            sentencia.setBoolean(12, especial.isEsFragil());
        }else
        {
            throw new SQLException("Tipo de equipaje fuera del catálogo esperado.");
        }
    }

    @Override
    public void actualizar(Equipaje equipaje) throws PersistenciaException
    {
        String sql = """
                UPDATE equipaje
                SET id_tipo = ?, id_cliente = ?, descripcion = ?, peso = ?, horas_custodia = ?, estado = ?,
                    tiene_candado = ?, compartimientos = ?, tamano = ?, tiene_ruedas = ?,
                    categoria = ?, es_fragil = ?
                WHERE codigo = ?
                """;

        try
        {
            if (guardar(sql, equipaje) == 0)
            {
                throw new PersistenciaException(
                        "No se pudo actualizar: no existe el equipaje " + equipaje.getCodigo() + ".");
            }
        } catch (SQLException e)
        {
            throw error("actualizar el equipaje", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException
    {
        String sql = "DELETE FROM equipaje WHERE codigo = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql))
        {
            sentencia.setString(1, codigo);

            if(sentencia.executeUpdate() == 0)
            {
                throw new PersistenciaException("No se pudo eliminar: no existe el equipaje " + codigo + ".");
            }
        }catch (SQLException e)
        {
            throw error("eliminar el equipaje", e);
        }
    }

    @Override
    public Optional<Cliente> buscarCliente(String identificador) throws PersistenciaException
    {
        String sql = "SELECT identificador, nombre, telefono FROM cliente WHERE identificador = ?";

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(sql))
        {
            sentencia.setString(1, identificador);

            try(ResultSet fila = sentencia.executeQuery())
            {
                if (fila.next())
                {
                    return Optional.of(new Cliente(fila.getString("identificador"),
                            fila.getString("nombre"), fila.getString("telefono")));
                }
                return Optional.empty();
            }
        }catch (SQLException e)
        {
            throw error("buscar el cliente", e);
        }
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