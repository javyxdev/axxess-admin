package sv.com.wingssystems.agelsa.repository;

import org.springframework.data.jpa.repository.Query;
import sv.com.wingssystems.agelsa.domain.BclClientesMarcas;
import sv.com.wingssystems.agelsa.utils.datatables.repository.DataTablesRepository;

import java.util.List;

public interface BclClientesMarcasRespository extends DataTablesRepository<BclClientesMarcas, Integer> {

    @Query("select x from BclClientesMarcas x where x.bclClientes.idCliente = :idCliente")
    List<BclClientesMarcas> findAllByCliente(Integer idCliente);

}
