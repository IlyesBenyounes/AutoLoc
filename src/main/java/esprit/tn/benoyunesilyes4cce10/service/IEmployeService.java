package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.EmployeDto;
import java.util.List;

public interface IEmployeService {
    EmployeDto add(EmployeDto employe);
    List<EmployeDto> getAll();
    EmployeDto getById(Long id);
    EmployeDto update(EmployeDto employe);
    void delete(Long id);
}
