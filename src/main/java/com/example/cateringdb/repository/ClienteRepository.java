package com.example.cateringdb.repository;

import com.example.cateringdb.dao.ClienteDAO;
import com.example.cateringdb.dao.PersistenciaException;
import com.example.cateringdb.modelo.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ClienteRepository {

    private final ClienteDAO dao;
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    public void cargar() throws PersistenciaException {
        clientes.setAll(dao.listar());
    }

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    public Cliente buscarPorRut(String rut) {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equalsIgnoreCase(rut.trim())) {
                return cliente;
            }
        }
        return null;
    }

    public void agregar(Cliente cliente) throws PersistenciaException {
        if (buscarPorRut(cliente.getRut()) != null) {
            throw new IllegalArgumentException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        dao.insertar(cliente);
        clientes.add(cliente);
    }
}
