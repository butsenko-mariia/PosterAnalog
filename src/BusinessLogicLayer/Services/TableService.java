package BusinessLogicLayer.Services;

import BusinessLogicLayer.Exceptions.NotFoundException;
import PersistanceLayer.Enums.TableStatus;
import PersistanceLayer.Models.RestaurantTable;
import PersistanceLayer.Repositories.TableRepository;
import PresantationLayer.DTO.TableDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class TableService {

    private final TableRepository tables;

    public List<TableDTO> getAll() {
        return tables.findAll().stream().map(TableDTO::from).toList();
    }

    public TableDTO create(TableDTO dto) {
        RestaurantTable table = new RestaurantTable();
        apply(table, dto);
        table.setStatus(TableStatus.FREE);
        return TableDTO.from(tables.save(table));
    }

    public TableDTO update(UUID id, TableDTO dto) {
        RestaurantTable table = tables.findById(id).orElseThrow(() -> new NotFoundException("Стіл не знайдено"));
        apply(table, dto);
        return TableDTO.from(table);
    }

    public void delete(UUID id) {
        if (!tables.existsById(id)) {
            throw new NotFoundException("Стіл не знайдено");
        }
        tables.deleteById(id);
    }

    private void apply(RestaurantTable table, TableDTO dto) {
        table.setName(dto.name());
        table.setHall(dto.hall());
        table.setXCoordinate(dto.xCoordinate());
        table.setYCoordinate(dto.yCoordinate());
    }
}
