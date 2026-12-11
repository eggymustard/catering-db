package com.example.cateringdb.dao;

import com.example.cateringdb.modelo.Cliente;
import com.example.cateringdb.modelo.ServicioBanqueteria;

import java.util.List;

public interface ServicioDAO {

    List<ServicioBanqueteria> listar(List<Cliente> clientes) throws PersistenciaException;

    void insertar(ServicioBanqueteria servicio) throws PersistenciaException;

    void actualizar(ServicioBanqueteria servicio) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}