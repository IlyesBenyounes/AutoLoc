package esprit.tn.benoyunesilyes4cce10.service;

import esprit.tn.benoyunesilyes4cce10.web.dto.ClientDto;
import java.util.List;

public interface IClientService {
    ClientDto add(ClientDto client);
    List<ClientDto> getAll();
    ClientDto getById(Long id);
    ClientDto update(ClientDto client);
    void delete(Long id);
}
