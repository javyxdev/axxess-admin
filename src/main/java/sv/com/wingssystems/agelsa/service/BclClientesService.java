package sv.com.wingssystems.agelsa.service;

import org.springframework.security.core.Authentication;
import sv.com.wingssystems.agelsa.domain.BclClientes;
import sv.com.wingssystems.agelsa.domain.BclClientesMarcas;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.select2.S2Request;
import sv.com.wingssystems.agelsa.utils.select2.S2Response;

import java.util.List;

public interface BclClientesService {

    BclClientes findById(Integer id);
    DataTablesOutput<BclClientes> findAll(DataTablesInput input, Authentication auth);
    ServiceResponse saveClienteAndMarcas(BclClientes bclClientesDTO, String idUsuario, Integer[] marcasList);
    ServiceResponse delete(BclClientes bclClientes);
    S2Response findAllMarcas(S2Request s2Request);
    S2Response findAllUbicaciones(S2Request s2Request);
    List<BclClientesMarcas> findAllMarcasByCliente(Integer idCliente);

}
