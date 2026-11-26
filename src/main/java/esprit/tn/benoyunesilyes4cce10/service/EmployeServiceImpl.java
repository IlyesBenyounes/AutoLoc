package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Agence;
import esprit.tn.benoyunesilyes4cce10.domain.Employe;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IAgenceRepository;
import esprit.tn.benoyunesilyes4cce10.repository.IEmployeRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.EmployeDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository agenceRepository;

    @Override
    @Transactional
    public EmployeDto add(EmployeDto dto) {
        Employe employe = new Employe();
        DtoMapper.copyFields(dto, employe);
        if (dto.getAgenceId() != null) {
            employe.setAgence(findAgence(dto.getAgenceId()));
        }
        return DtoMapper.toDto(employeRepository.save(employe));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeDto> getAll() {
        return employeRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeDto getById(Long id) {
        return DtoMapper.toDto(findEmploye(id));
    }

    @Override
    @Transactional
    public EmployeDto update(EmployeDto dto) {
        if (dto.getIdEmploye() == null) {
            throw new IllegalArgumentException("idEmploye est obligatoire pour la mise à jour");
        }
        Employe existing = findEmploye(dto.getIdEmploye());
        DtoMapper.copyFields(dto, existing);
        existing.setAgence(dto.getAgenceId() != null ? findAgence(dto.getAgenceId()) : null);
        return DtoMapper.toDto(employeRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }

    private Employe findEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    private Agence findAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
