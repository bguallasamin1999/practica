package ec.com.textilpadilla.sistema.security.dto;

import java.util.ArrayList;
import java.util.List;

public class MenuDto {
    public Long idMenu;
    public Long parentId;
    public String label;
    public String icon;
    public String route;
    public Integer orden;
    public List<MenuDto> children = new ArrayList<>();
}
