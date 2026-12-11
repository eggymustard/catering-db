package com.example.cateringdb.dao;

import com.example.cateringdb.modelo.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> listar() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}
