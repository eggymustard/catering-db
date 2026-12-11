package com.example.cateringdb.repository;

import com.example.cateringdb.dao.PersistenciaException;
import com.example.cateringdb.dao.ServicioDAO;
import com.example.cateringdb.modelo.Cliente;
import com.example.cateringdb.modelo.ServicioBanqueteria;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class ServicioRepository {

    private final ServicioDAO dao;
    private final ObservableList<ServicioBanqueteria> servicios = FXCollections.observableArrayList();

    public ServicioRepository(ServicioDAO dao) {
        this.dao = dao;
    }

    public void cargar(List<Cliente> clientes) throws PersistenciaException {
        servicios.setAll(dao.listar(clientes));
    }

    public ObservableList<ServicioBanqueteria> getServicios() {
        return servicios;
    }

    public ServicioBanqueteria buscarPorCodigo(String codigo) {
        for (ServicioBanqueteria servicio : servicios) {
            if (servicio.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return servicio;
            }
        }
        return null;
    }

    public void agregar(ServicioBanqueteria servicio) throws PersistenciaException {
        if (buscarPorCodigo(servicio.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un servicio con el código " + servicio.getCodigo() + ".");
        }
        dao.insertar(servicio);
        servicios.add(servicio);
    }

    public void actualizar(ServicioBanqueteria servicio) throws PersistenciaException {
        ServicioBanqueteria anterior = buscarPorCodigo(servicio.getCodigo());
        dao.actualizar(servicio);
        servicios.set(servicios.indexOf(anterior), servicio);
    }

    public void eliminar(ServicioBanqueteria servicio) throws PersistenciaException {
        dao.eliminar(servicio.getCodigo());
        servicios.remove(servicio);
    }

    public void avanzarEstado(ServicioBanqueteria servicio) throws PersistenciaException {
        String estadoAnterior = servicio.getEstado();
        servicio.avanzarEstado();
        try {
            dao.actualizar(servicio);
        } catch (PersistenciaException e) {
            servicio.setEstado(estadoAnterior);
            throw e;
        }
        servicios.set(servicios.indexOf(servicio), servicio);
    }

    public int calcularTotal() {
        int total = 0;
        for (ServicioBanqueteria servicio : servicios) {
            total += servicio.calcularCosto();
        }
        return total;
    }
}
