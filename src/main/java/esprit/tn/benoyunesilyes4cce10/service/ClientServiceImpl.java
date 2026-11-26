package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.domain.Client;
import esprit.tn.benoyunesilyes4cce10.exception.ResourceNotFoundException;
import esprit.tn.benoyunesilyes4cce10.repository.IClientRepository;
import esprit.tn.benoyunesilyes4cce10.web.dto.ClientDto;
import esprit.tn.benoyunesilyes4cce10.web.mapper.DtoMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;

    @Override
    @Transactional
    public ClientDto add(ClientDto dto) {
        Client client = new Client();
        DtoMapper.copyFields(dto, client);
        return DtoMapper.toDto(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getAll() {
        return clientRepository.findAll().stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDto getById(Long id) {
        return DtoMapper.toDto(findClient(id));
    }

    @Override
    @Transactional
    public ClientDto update(ClientDto dto) {
        if (dto.getIdClient() == null) {
            throw new IllegalArgumentException("idClient est obligatoire pour la mise à jour");
        }
        Client existing = findClient(dto.getIdClient());
        DtoMapper.copyFields(dto, existing);
        return DtoMapper.toDto(clientRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client", id);
        }
        clientRepository.deleteById(id);
    }

    private Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
