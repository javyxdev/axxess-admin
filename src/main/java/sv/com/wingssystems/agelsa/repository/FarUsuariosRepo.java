package sv.com.wingssystems.agelsa.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.GrantedAuthority;
import sv.com.wingssystems.agelsa.domain.FarUsuarios;
import sv.com.wingssystems.agelsa.utils.datatables.repository.DataTablesRepository;

import java.util.List;

public interface FarUsuariosRepo extends DataTablesRepository<FarUsuarios, String> {

    @Query(value = "select ID_OPCION as authority\n" +
            "from far_usuario_opciones\n" +
            "where ID_USUARIO = :idUser\n" +
            "UNION\n" +
            "select ID_OPCION as authority\n" +
            "from far_usuarios_perfiles_opciones\n" +
            "where ID_PERFIL_USUARIO = (select far_usuarios.ID_PERFIL_USUARIO from far_usuarios where ID_USUARIO = :idUser)", nativeQuery = true)
    List<GrantedAuthority> getUserAuthorities(@Param("idUser") String idUser);

    @Query(value = "select 'WEB001' as authority\n" +
            "union select 'WEB002'\n" +
            "union select 'WEB003'\n" +
            "union select 'WEB004'\n" +
            "union select 'WEB005'\n" +
            "union select 'WEB006'\n" +
            "union select 'WEB007'\n" +
            "union select 'WEB008'\n" +
            "union select 'WEB009'\n" +
            "union select 'WEB010'\n" +
            "union select 'WEB011'", nativeQuery = true)
    List<GrantedAuthority>  getAllAuthoritiesForTesting();
}
