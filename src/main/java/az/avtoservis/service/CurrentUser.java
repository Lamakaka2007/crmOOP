package az.avtoservis.service;

import az.avtoservis.model.Employee;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Giriş etmiş işçi. Servisin id-si formadan yox, buradan götürülür. */
public record CurrentUser(Long id, Long workshopId, String workshopName, String name, String role,
                          String username, String passwordHash, String authority) implements UserDetails {

    public static CurrentUser of(Employee e) {
        return new CurrentUser(e.getId(), e.getWorkshop().getId(), e.getWorkshop().getName(), e.getName(),
                e.getRole(), e.getUsername(), e.getPasswordHash(), e.getAuthority());
    }

    public boolean isMechanic() { return authority.equals("ROLE_MECHANIC"); }

    /** Tarixçədə görünən imza: "Rauf (Usta)". */
    public String signature() { return name + " (" + role + ")"; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(authority));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return username; }

    @Override
    public String toString() { return "CurrentUser[" + username + "]"; } // hash loqa düşməsin
}
