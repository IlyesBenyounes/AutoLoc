package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Equipement;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IEquipementRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.EquipementDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional
    public EquipementDto add(EquipementDto dto) {
        Equipement equipement = new Equipement();
        DtoMapper.copyFields(dto, equipement);
        return DtoMapper.toDto(equipementRepository.save(equipement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipementDto> getAll() {
        return equipementRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EquipementDto getById(Long id) {
        return DtoMapper.toDto(findEquipement(id));
    }

    @Override
    @Transactional
    public EquipementDto update(EquipementDto dto) {
        if (dto.getIdEquipement() == null) {
            throw new IllegalArgumentException("idEquipement est obligatoire pour la mise à jour");
        }
        Equipement existing = findEquipement(dto.getIdEquipement());
        DtoMapper.copyFields(dto, existing);
        return DtoMapper.toDto(equipementRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!equipementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        equipementRepository.deleteById(id);
    }

    private Equipement findEquipement(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}
