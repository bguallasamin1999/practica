package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.RolRequest;
import ec.com.textilpadilla.sistema.security.entity.Rol;

import java.util.List;

public interface RolAdminService {
    List<Rol> listAll();
    List<Rol> listActive();
    Rol create(RolRequest request);
    Rol update(Long id, RolRequest request);
    Rol toggleEstado(Long id);
}
