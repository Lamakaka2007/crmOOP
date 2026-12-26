package az.avtoservis.service;

import az.avtoservis.model.*;
import az.avtoservis.repository.EmployeeRepository;
import az.avtoservis.repository.WorkshopRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Servisin qeydiyyatı, işçilər və giriş. */
@Service
@Transactional
public class AccountService implements UserDetailsService {
    private final EmployeeRepository employees;
    private final WorkshopRepository workshops;
    private final PasswordEncoder passwordEncoder;

    public AccountService(EmployeeRepository employees, WorkshopRepository workshops,
                          PasswordEncoder passwordEncoder) {
        this.employees = employees;
        this.workshops = workshops;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUser loadUserByUsername(String username) {
        return employees.findByUsername(normalize(username)).map(CurrentUser::of)
                .orElseThrow(() -> new UsernameNotFoundException("not found"));
    }

    public Owner registerWorkshop(String workshopName, String address, String phone, Location location,
                                  Collection<String> brands, String ownerName, String username, String password) {
        if (brands == null || brands.isEmpty()) {
            throw new RuleException("Ən azı bir marka seçin");
        }
        String login = freeUsername(username);
        String hash = hash(password);
        Workshop workshop = workshops.save(new Workshop(workshopName, address, phone, location, brands));
        return employees.save(new Owner(workshop, ownerName, phone, login, hash));
    }

    public Employee addEmployee(CurrentUser owner, String position, String name, String phone,
                                String specialty, String username, String password) {
        Workshop workshop = workshops.getReferenceById(owner.workshopId());
        String login = freeUsername(username);
        String hash = hash(password);
        Employee employee = switch (position) {
            case "ADMIN" -> new Admin(workshop, name, phone, login, hash);
            case "MECHANIC" -> new Mechanic(workshop, name, phone, login, hash, specialty);
            default -> throw new RuleException("Vəzifə seçilməyib");
        };
        return employees.save(employee);
    }

    @Transactional(readOnly = true)
    public List<Employee> team(CurrentUser user) {
        return employees.findByWorkshopIdOrderByName(user.workshopId());
    }

    @Transactional(readOnly = true)
    public List<Mechanic> mechanics(CurrentUser user) {
        return employees.findMechanics(user.workshopId());
    }

    private String freeUsername(String raw) {
        String username = normalize(raw);
        if (!username.matches("[a-z0-9._-]{3,30}")) {
            throw new RuleException("İstifadəçi adı 3-30 simvol olmalıdır: latın hərfi, rəqəm, nöqtə");
        }
        if (employees.existsByUsername(username)) {
            throw new RuleException("Bu istifadəçi adı artıq tutulub");
        }
        return username;
    }

    private String hash(String password) {
        // BCrypt yalnız ilk 72 baytı nəzərə alır
        if (password == null || password.length() < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new RuleException("Şifrə ən azı 8 simvol olmalıdır");
        }
        return passwordEncoder.encode(password);
    }

    private static String normalize(String username) {
        return username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
    }
}
