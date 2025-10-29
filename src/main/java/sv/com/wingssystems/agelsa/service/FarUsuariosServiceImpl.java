package sv.com.wingssystems.agelsa.service;

import org.springframework.core.env.Environment;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import sv.com.wingssystems.agelsa.config.SpringSecurityUser;
import sv.com.wingssystems.agelsa.domain.FarUsuarios;
import sv.com.wingssystems.agelsa.repository.FarUsuariosRepo;

import java.util.Arrays;
import java.util.Optional;

@Service
public class FarUsuariosServiceImpl implements FarUsuariosService, UserDetailsService {

    private final FarUsuariosRepo farUsuariosRepo;

    private final Environment environment;


    public FarUsuariosServiceImpl(FarUsuariosRepo farUsuariosRepo, Environment environment) {
        this.farUsuariosRepo = farUsuariosRepo;
        this.environment = environment;
    }

    @Override
    public UserDetails loadUserByUsername(String s) throws UsernameNotFoundException {
        Optional<FarUsuarios> optionalFarUsuarios = farUsuariosRepo.findById(s);
        if (optionalFarUsuarios.isPresent()) {
            FarUsuarios farUsuarios = optionalFarUsuarios.get();
            SpringSecurityUser user = new SpringSecurityUser();
            user.setUsername(farUsuarios.getIdUsuario());
            user.setPassword(farUsuarios.getContrasena());
            user.setIsEnabled(farUsuarios.getActivo().equals("A"));
           // user.setIdEmpresa(farUsuarios.getIdEmpresa());
            user.setIdSucursal(farUsuarios.getIdSucursal());
            if (Arrays.asList(environment.getActiveProfiles()).contains("dev")) {
                user.setAuthorities(farUsuariosRepo.getAllAuthoritiesForTesting());
            } else {
                user.setAuthorities(farUsuariosRepo.getUserAuthorities(farUsuarios.getIdUsuario()));
            }
            return user;
        } else {
            throw new UsernameNotFoundException(s + " Not Found");
        }
    }
}
