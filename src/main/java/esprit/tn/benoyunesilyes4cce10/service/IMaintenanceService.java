package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.MaintenanceDto;
import java.util.List;

public interface IMaintenanceService {
    MaintenanceDto add(MaintenanceDto maintenance);
    List<MaintenanceDto> getAll();
    MaintenanceDto getById(Long id);
    MaintenanceDto update(MaintenanceDto maintenance);
    void delete(Long id);
}
