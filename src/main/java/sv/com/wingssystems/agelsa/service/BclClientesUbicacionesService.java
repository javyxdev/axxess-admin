package sv.com.wingssystems.agelsa.service;

import sv.com.wingssystems.agelsa.domain.BclUbicaciones;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;

public interface BclClientesUbicacionesService {

    BclUbicaciones findById(Integer id);
    DataTablesOutput<BclUbicaciones> findAll(DataTablesInput input);
    ServiceResponse save(BclUbicaciones bclUbicacionesDTO, String idUsuario);
    ServiceResponse delete(BclUbicaciones bclUbicaciones);

}
