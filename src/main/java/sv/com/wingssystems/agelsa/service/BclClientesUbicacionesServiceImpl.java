package sv.com.wingssystems.agelsa.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import sv.com.wingssystems.agelsa.config.SpringSecurityUser;
import sv.com.wingssystems.agelsa.domain.BclClientes;
import sv.com.wingssystems.agelsa.domain.BclClientesMarcas;
import sv.com.wingssystems.agelsa.domain.BclUbicaciones;
import sv.com.wingssystems.agelsa.domain.FarUsuarios;
import sv.com.wingssystems.agelsa.repository.*;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.ServiceResponse;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.specificationbuilder.GenericSpecificationBuilder;
import sv.com.wingssystems.agelsa.utils.specificationbuilder.RelationType;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class BclClientesUbicacionesServiceImpl implements BclClientesUbicacionesService{

    private final BclUbicacionesRepository bclUbicacionesRepository;

    public BclClientesUbicacionesServiceImpl(BclUbicacionesRepository bclUbicacionesRepository) {
        this.bclUbicacionesRepository = bclUbicacionesRepository;
    }

    @Override
    public BclUbicaciones findById(Integer id) {
        Optional<BclUbicaciones> optionalBclUbicaciones = bclUbicacionesRepository.findById(id);
        return optionalBclUbicaciones.orElseThrow(IllegalArgumentException::new);
    }

    @Override
    public DataTablesOutput<BclUbicaciones> findAll(DataTablesInput input) {
        Specification<BclUbicaciones> specification = GenericSpecificationBuilder.of(BclUbicaciones.class).build();
        return bclUbicacionesRepository.findAll(input, null, specification);
    }

    @Override
    @Transactional
    public ServiceResponse save(BclUbicaciones bclUbicacionesDTO, String idUsuario){
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        BclUbicaciones bclUbicaciones  = new BclUbicaciones();
        BeanUtils.copyProperties(bclUbicacionesDTO, bclUbicaciones,
                Constants.getNullPropertyNames(bclUbicacionesDTO));

        if (bclUbicaciones.getIdUbicacion() == null) {
            LocalDateTime today = LocalDateTime.now();
            bclUbicaciones.setFechaCreacion(today);
            bclUbicaciones.setIdUsuarioCreacion(idUsuario);
            bclUbicacionesRepository.save(bclUbicaciones);
        } else {
            Optional<BclUbicaciones> optionalBclUbicaciones = bclUbicacionesRepository.findById(bclUbicaciones.getIdUbicacion());
            if (optionalBclUbicaciones.isPresent()) {
                BclUbicaciones bclUbicacionesCurrent = optionalBclUbicaciones.get();
                BeanUtils.copyProperties(bclUbicaciones, bclUbicacionesCurrent,
                        Constants.getNullPropertyNames(bclUbicaciones));
                bclUbicacionesRepository.save(bclUbicacionesCurrent);
            } else {
                serviceResponse.setMessage(Constants.MSG_NOT_FOUND);
                return serviceResponse;
            }
        }
        serviceResponse.setSuccess(true);
        return serviceResponse;
    }

    @Override
    @Transactional
    public ServiceResponse delete(BclUbicaciones bclUbicaciones) {
        ServiceResponse serviceResponse = ServiceResponse.of(false);
        Optional<BclUbicaciones> optionalBclUbicaciones = bclUbicacionesRepository.findById(bclUbicaciones.getIdUbicacion());
        if (optionalBclUbicaciones.isPresent()) {
            bclUbicacionesRepository.delete(optionalBclUbicaciones.get());
            serviceResponse.setSuccess(true);
        }
        return serviceResponse;
    }

}
