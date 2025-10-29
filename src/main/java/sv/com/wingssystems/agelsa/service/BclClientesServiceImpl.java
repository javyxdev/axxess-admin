package sv.com.wingssystems.agelsa.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import sv.com.wingssystems.agelsa.config.SpringSecurityUser;
import sv.com.wingssystems.agelsa.domain.*;
import sv.com.wingssystems.agelsa.repository.*;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.select2.S2Request;
import sv.com.wingssystems.agelsa.utils.select2.S2Response;
import sv.com.wingssystems.agelsa.utils.specificationbuilder.GenericSpecificationBuilder;
import sv.com.wingssystems.agelsa.utils.specificationbuilder.RelationType;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class BclClientesServiceImpl implements BclClientesService {

    private final BclClientesRepository bclClientesRepository;
    private final BclUbicacionesRepository bclUbicacionesRepository;
    private final BclClientesMarcasRespository bclClientesMarcasRespository;
    private final FarUsuariosRepo farUsuariosRepo;
    private final FarMarcasRepository farMarcasRepository;

    public BclClientesServiceImpl(BclClientesRepository bclClientesRepository,
                                  BclUbicacionesRepository bclUbicacionesRepository,
                                  BclClientesMarcasRespository bclClientesMarcasRespository,
                                  FarUsuariosRepo farUsuariosRepo,
                                  FarMarcasRepository farMarcasRepository
                                  ) {
        this.bclClientesRepository = bclClientesRepository;
        this.bclUbicacionesRepository = bclUbicacionesRepository;
        this.bclClientesMarcasRespository = bclClientesMarcasRespository;
        this.farUsuariosRepo = farUsuariosRepo;
        this.farMarcasRepository = farMarcasRepository;
    }

    @Override
    public BclClientes findById(Integer id) {
        Optional<BclClientes> optionalBclClientes = bclClientesRepository.findById(id);
        return optionalBclClientes.orElseThrow(IllegalArgumentException::new);
    }

    @Override
    public DataTablesOutput<BclClientes> findAll(DataTablesInput input, Authentication auth) {
        SpringSecurityUser user = (SpringSecurityUser) auth.getPrincipal();
        String idUsuario = user.getUsername();

        Specification<BclClientes> specification = GenericSpecificationBuilder.of(BclClientes.class)
                .equals("farUsuarioCreacion.idUsuario", idUsuario, RelationType.TO_ONE).build();
        return bclClientesRepository.findAll(input, null, specification);
    }

    @Override
    @Transactional
    public ServiceResponse saveClienteAndMarcas(BclClientes bclClientesDTO, String idUsuario, Integer[] marcas){
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        BclClientes bclClientes  = new BclClientes();
        BeanUtils.copyProperties(bclClientesDTO, bclClientes,
                Constants.getNullPropertyNames(bclClientesDTO));

        if (bclClientes.getIdCliente() == null) {
            Optional<FarUsuarios> usuarioCreacionOptional = farUsuariosRepo.findById(idUsuario);
            LocalDateTime today = LocalDateTime.now();
            bclClientes.setFechaCreacion(today);
            if(usuarioCreacionOptional.isPresent()){
                FarUsuarios usuarioCreacion = usuarioCreacionOptional.get();
                bclClientes.setFarUsuarioCreacion(usuarioCreacion);
            }
            bclClientesRepository.save(bclClientes);
            saveClientesMarcas(bclClientes,marcas);
        } else {
            Optional<BclClientes> optionalBclClientes = bclClientesRepository.findById(bclClientes.getIdCliente());
            if (optionalBclClientes.isPresent()) {
                BclClientes bclClientesCurrent = optionalBclClientes.get();
                BeanUtils.copyProperties(optionalBclClientes, bclClientesCurrent,
                        Constants.getNullPropertyNames(optionalBclClientes));
                bclClientesRepository.save(bclClientesCurrent);
                saveClientesMarcas(bclClientesCurrent,marcas);
            } else {
                serviceResponse.setMessage(Constants.MSG_NOT_FOUND);
                return serviceResponse;
            }
        }
        serviceResponse.setSuccess(true);
        return serviceResponse;
    }

    private void saveClientesMarcas(BclClientes bclClientes, Integer[] marcas){

        /* Primero se eliminan las marcas existentes para el registro del cliente */
        List<BclClientesMarcas> listOld = bclClientesMarcasRespository.findAllByCliente(bclClientes.getIdCliente());
        if(!listOld.isEmpty()){
            bclClientesMarcasRespository.deleteAll(listOld);
        }

        /* Luego creamos una nueva lista de marcas para el cliente y la guardamos. */
        List<BclClientesMarcas> listNew = new ArrayList<>();
        for (Integer marca : marcas) {
           BclClientesMarcas bclClientesMarcas = new BclClientesMarcas();
            Optional<FarMarcas> farMarcasOptional = farMarcasRepository.findById(marca);
            if(farMarcasOptional.isPresent()){
                FarMarcas  farMarcas = farMarcasOptional.get();
                bclClientesMarcas.setBclClientes(bclClientes);
                bclClientesMarcas.setFarMarcas(farMarcas);
                listNew.add(bclClientesMarcas);
            }
        }
        bclClientesMarcasRespository.saveAll(listNew);
    }

    @Override
    @Transactional
    public ServiceResponse delete(BclClientes bclClientes) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        Optional<BclClientes> optionalBclClientes = bclClientesRepository.findById(bclClientes.getIdCliente());
        if (optionalBclClientes.isPresent()) {
            /* Primero se eliminan los registros hijos de la tabla BCL_CLIENTES_MARCAS */
            List<BclClientesMarcas> listClientesMarcas = bclClientesMarcasRespository.findAllByCliente(bclClientes.getIdCliente());
            if(!listClientesMarcas.isEmpty()){
                bclClientesMarcasRespository.deleteAll(listClientesMarcas);
            }
            /* Por último se elimina el registro padre de cliente de la tabla BCL_CLIENTES */
            bclClientesRepository.delete(optionalBclClientes.get());

            serviceResponse.setSuccess(true);
        }
        return serviceResponse;
    }

    @Override
    public S2Response findAllMarcas(S2Request s2Request) {

        return farMarcasRepository.findAll(s2Request, null);
    }

    @Override
    public S2Response findAllUbicaciones(S2Request s2Request) {
        return bclUbicacionesRepository.findAll(s2Request, null);
    }

    @Override
    public List<BclClientesMarcas> findAllMarcasByCliente(Integer idCliente){
        return bclClientesMarcasRespository.findAllByCliente(idCliente);
    }

}
