package com.example.cateringdb.dao;

import com.example.cateringdb.conexion.ConexionBD;
import com.example.cateringdb.modelo.Cliente;
import com.example.cateringdb.modelo.ClienteEmpresa;
import com.example.cateringdb.modelo.ClientePersona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    private static final String SQL_LISTAR =
            "SELECT c.rut, c.telefono, c.correo, p.nombre, p.apellido, e.razon_social, e.nombre_contacto "
            + "FROM cliente c "
            + "LEFT JOIN cliente_persona p ON p.rut = c.rut "
            + "LEFT JOIN cliente_empresa e ON e.rut = c.rut "
            + "ORDER BY c.rut";

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO cliente (rut, telefono, correo) VALUES (?, ?, ?)")) {
                    ps.setString(1, cliente.getRut());
                    ps.setString(2, cliente.getTelefono());
                    ps.setString(3, cliente.getCorreo());
                    ps.executeUpdate();
                }
                if (cliente instanceof ClientePersona persona) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO cliente_persona (rut, nombre, apellido) VALUES (?, ?, ?)")) {
                        ps.setString(1, persona.getRut());
                        ps.setString(2, persona.getNombre());
                        ps.setString(3, persona.getApellido());
                        ps.executeUpdate();
                    }
                } else if (cliente instanceof ClienteEmpresa empresa) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO cliente_empresa (rut, razon_social, nombre_contacto) VALUES (?, ?, ?)")) {
                        ps.setString(1, empresa.getRut());
                        ps.setString(2, empresa.getRazonSocial());
                        ps.setString(3, empresa.getNombreContacto());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente " + cliente.getRut() + ".", e);
        }
    }

    static Cliente mapear(ResultSet rs) throws SQLException {
        String rut = rs.getString("rut");
        String telefono = rs.getString("telefono");
        String correo = rs.getString("correo");
        if (rs.getString("nombre") != null) {
            return new ClientePersona(rut, telefono, correo, rs.getString("nombre"), rs.getString("apellido"));
        }
        return new ClienteEmpresa(rut, telefono, correo, rs.getString("razon_social"), rs.getString("nombre_contacto"));
    }
}
