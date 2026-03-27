package ec.com.textilpadilla.sistema.security.mapper;

import ec.com.textilpadilla.sistema.security.dto.MenuDto;
import ec.com.textilpadilla.sistema.security.entity.Menu;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MenuMapper {

    public List<MenuDto> buildTree(List<Menu> list) {
        Map<Long, MenuDto> map = new LinkedHashMap<>();

        for (Menu m : list) {
            MenuDto dto = new MenuDto();
            dto.idMenu = m.getIdMenu();
            dto.parentId = m.getParentId();
            dto.label = m.getLabel();
            dto.icon = m.getIcon();
            dto.route = m.getRoute();
            dto.orden = m.getOrden();
            map.put(dto.idMenu, dto);
        }

        List<MenuDto> roots = new ArrayList<>();
        for (MenuDto dto : map.values()) {
            if (dto.parentId == null) {
                roots.add(dto);
            } else {
                MenuDto parent = map.get(dto.parentId);
                if (parent != null) parent.children.add(dto);
                else roots.add(dto);
            }
        }

        Comparator<MenuDto> byOrden = Comparator.comparingInt(x -> x.orden == null ? 0 : x.orden);
        roots.sort(byOrden);
        for (MenuDto r : roots) r.children.sort(byOrden);

        return roots;
    }
}
