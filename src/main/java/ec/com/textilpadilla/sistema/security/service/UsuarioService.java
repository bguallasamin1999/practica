package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.*;
import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    List<UserResponse> listar();
    UserResponse crear(CreateUserRequest req);
    UserResponse actualizar(int id, UpdateUserRequest req);
    void resetPassword(int id, ResetPasswordRequest req);
    void eliminar(int id);
    boolean existsByUsername(String username);
    Usuario createUser(RegisterRequest req);
    void markLastLogin(String username);
    Optional<Usuario> findByUsername(String username);
    Usuario saveDirectly(Usuario usuario);
    UserResponse changeStatus(int id, EstadoUsuario nuevoEstado, String motivo, String adminUsername);
}
