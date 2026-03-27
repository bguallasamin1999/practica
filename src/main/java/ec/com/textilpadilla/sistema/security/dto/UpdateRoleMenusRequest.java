package ec.com.textilpadilla.sistema.security.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateRoleMenusRequest {
    private List<Long> menuIds;
}
