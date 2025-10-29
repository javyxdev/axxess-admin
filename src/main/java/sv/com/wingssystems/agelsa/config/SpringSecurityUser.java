package sv.com.wingssystems.agelsa.config;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Data
public class SpringSecurityUser implements UserDetails {

    private static final Boolean IS_ACCOUNT_NON_EXPIRED = Boolean.TRUE;
    private static final Boolean IS_ACCOUNT_NON_LOCKED = Boolean.TRUE;
    private static final Boolean IS_CREDENTIALS_NON_EXPIRED = Boolean.TRUE;
    private Boolean isEnabled;
    private String username;
    private String password;

    private Integer idEmpresa;

    private Integer idSucursal;
    private Collection<GrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return IS_ACCOUNT_NON_EXPIRED;
    }

    @Override
    public boolean isAccountNonLocked() {
        return IS_ACCOUNT_NON_LOCKED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return IS_CREDENTIALS_NON_EXPIRED;
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }

    /*@Data
    public class CustomAuthority implements GrantedAuthority {
        private String authority;

        @Override
        public String getAuthority() {
            return authority;
        }

    }*/
}
