package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Agence;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IAgenceRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.AgenceDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    @Transactional
    public AgenceDto add(AgenceDto dto) {
        Agence agence = new Agence();
        DtoMapper.copyFields(dto, agence);
        return DtoMapper.toDto(agenceRepository.save(agence));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDto> getAll() {
        return agenceRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDto getById(Long id) {
        return DtoMapper.toDto(findAgence(id));
    }

    @Override
    @Transactional
    public AgenceDto update(AgenceDto dto) {
        if (dto.getIdAgence() == null) {
            throw new IllegalArgumentException("idAgence est obligatoire pour la mise à jour");
        }
        Agence existing = findAgence(dto.getIdAgence());
        DtoMapper.copyFields(dto, existing);
        return DtoMapper.toDto(agenceRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    private Agence findAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
    @Override
    @Transactional(readOnly = true)
    public List<AgenceDto> getByVilleAndAdresse(String ville, String adresse) {
        return agenceRepository.findByVilleContainingIgnoreCaseAndAdresse(ville, adresse).stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AgenceDto getByNom(String nom) {
        Agence agence = agenceRepository.findByNom(nom);
        if (agence == null) {
            throw new ResourceNotFoundException("Agence introuvable avec le nom " + nom);
        }
        return DtoMapper.toDto(agence);
    }

}
