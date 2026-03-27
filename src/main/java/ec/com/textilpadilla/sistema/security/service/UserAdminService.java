package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.UserDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserAdminService {
    List<UserDto> list();
    Page<UserDto> listPage(String q, String rol, Boolean activo, int page, int size, String sort);
    UserDto setActive(int id, boolean value);
    UserDto setRole(int id, String rol);
}
