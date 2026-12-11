package com.example.cateringdb.dao;

import com.example.cateringdb.conexion.ConexionBD;
import com.example.cateringdb.modelo.Buffet;
import com.example.cateringdb.modelo.Cliente;
import com.example.cateringdb.modelo.Coctel;
import com.example.cateringdb.modelo.MenuServido;
import com.example.cateringdb.modelo.ServicioBanqueteria;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicioJdbcDAO implements ServicioDAO {

    private static final String SQL_LISTAR =
            "SELECT s.codigo, s.fecha_evento, s.cantidad_invitados, s.comuna, s.estado, s.rut_cliente, "
                    + "c.bocados_por_persona, c.tipo_bocado, b.cantidad_estaciones, b.incluye_postres, "
                    + "m.cantidad_tiempos, m.tipo_menu "
                    + "FROM servicio s "
                    + "LEFT JOIN coctel c ON c.codigo = s.codigo "
                    + "LEFT JOIN buffet b ON b.codigo = s.codigo "
                    + "LEFT JOIN menu_servido m ON m.codigo = s.codigo "
                    + "ORDER BY s.codigo";

    @Override
    public List<ServicioBanqueteria> listar(List<Cliente> clientes) throws PersistenciaException {
        List<ServicioBanqueteria> servicios = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                servicios.add(mapear(rs, buscarCliente(clientes, rs.getString("rut_cliente"))));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los servicios.", e);
        }
        return servicios;
    }

    @Override
    public void insertar(ServicioBanqueteria servicio) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente) "
                                + "VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, servicio.getCodigo());
                    ps.setDate(2, Date.valueOf(servicio.getFechaEvento()));
                    ps.setInt(3, servicio.getCantidadInvitados());
                    ps.setString(4, servicio.getComuna());
                    ps.setString(5, servicio.getEstado());
                    ps.setString(6, servicio.getCliente().getRut());
                    ps.executeUpdate();
                }
                insertarDatosPropios(con, servicio);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el servicio " + servicio.getCodigo() + ".", e);
        }
    }

    @Override
    public void actualizar(ServicioBanqueteria servicio) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE servicio SET fecha_evento = ?, cantidad_invitados = ?, comuna = ?, estado = ?, "
                                + "rut_cliente = ? WHERE codigo = ?")) {
                    ps.setDate(1, Date.valueOf(servicio.getFechaEvento()));
                    ps.setInt(2, servicio.getCantidadInvitados());
                    ps.setString(3, servicio.getComuna());
                    ps.setString(4, servicio.getEstado());
                    ps.setString(5, servicio.getCliente().getRut());
                    ps.setString(6, servicio.getCodigo());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("No existe el servicio " + servicio.getCodigo());
                    }
                }
                actualizarDatosPropios(con, servicio);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el servicio " + servicio.getCodigo() + ".", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM servicio WHERE codigo = ?")) {
            ps.setString(1, codigo);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el servicio " + codigo + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el servicio " + codigo + ".", e);
        }
    }

    private void insertarDatosPropios(Connection con, ServicioBanqueteria servicio) throws SQLException {
        if (servicio instanceof Coctel coctel) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO coctel (codigo, bocados_por_persona, tipo_bocado) VALUES (?, ?, ?)")) {
                ps.setString(1, coctel.getCodigo());
                ps.setInt(2, coctel.getBocadosPorPersona());
                ps.setString(3, coctel.getTipoBocado());
                ps.executeUpdate();
            }
        } else if (servicio instanceof Buffet buffet) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO buffet (codigo, cantidad_estaciones, incluye_postres) VALUES (?, ?, ?)")) {
                ps.setString(1, buffet.getCodigo());
                ps.setInt(2, buffet.getCantidadEstaciones());
                ps.setBoolean(3, buffet.isIncluyePostres());
                ps.executeUpdate();
            }
        } else if (servicio instanceof MenuServido menu) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO menu_servido (codigo, cantidad_tiempos, tipo_menu) VALUES (?, ?, ?)")) {
                ps.setString(1, menu.getCodigo());
                ps.setInt(2, menu.getCantidadTiempos());
                ps.setString(3, menu.getTipoMenu());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarDatosPropios(Connection con, ServicioBanqueteria servicio) throws SQLException {
        if (servicio instanceof Coctel coctel) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE coctel SET bocados_por_persona = ?, tipo_bocado = ? WHERE codigo = ?")) {
                ps.setInt(1, coctel.getBocadosPorPersona());
                ps.setString(2, coctel.getTipoBocado());
                ps.setString(3, coctel.getCodigo());
                ps.executeUpdate();
            }
        } else if (servicio instanceof Buffet buffet) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE buffet SET cantidad_estaciones = ?, incluye_postres = ? WHERE codigo = ?")) {
                ps.setInt(1, buffet.getCantidadEstaciones());
                ps.setBoolean(2, buffet.isIncluyePostres());
                ps.setString(3, buffet.getCodigo());
                ps.executeUpdate();
            }
        } else if (servicio instanceof MenuServido menu) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE menu_servido SET cantidad_tiempos = ?, tipo_menu = ? WHERE codigo = ?")) {
                ps.setInt(1, menu.getCantidadTiempos());
                ps.setString(2, menu.getTipoMenu());
                ps.setString(3, menu.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    private Cliente buscarCliente(List<Cliente> clientes, String rut) throws SQLException {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        throw new SQLException("El servicio apunta a un cliente que no existe: " + rut);
    }

    private ServicioBanqueteria mapear(ResultSet rs, Cliente cliente) throws SQLException {
        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_evento").toLocalDate();
        int invitados = rs.getInt("cantidad_invitados");
        String comuna = rs.getString("comuna");
        String estado = rs.getString("estado");
        if (rs.getString("tipo_bocado") != null) {
            return new Coctel(codigo, fecha, invitados, comuna, cliente, estado,
                    rs.getInt("bocados_por_persona"), rs.getString("tipo_bocado"));
        } else if (rs.getString("tipo_menu") != null) {
            return new MenuServido(codigo, fecha, invitados, comuna, cliente, estado,
                    rs.getInt("cantidad_tiempos"), rs.getString("tipo_menu"));
        }
        return new Buffet(codigo, fecha, invitados, comuna, cliente, estado,
                rs.getInt("cantidad_estaciones"), rs.getBoolean("incluye_postres"));
    }
}
