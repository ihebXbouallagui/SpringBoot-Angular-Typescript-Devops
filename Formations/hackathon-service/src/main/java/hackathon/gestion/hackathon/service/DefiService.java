package hackathon.gestion.hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.gestion.hackathon.model.Defi;
import hackathon.gestion.hackathon.repository.DefiRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DefiService {

    public final DefiRepository defiRepository ;
    public Defi createDefi(Defi defi) {
        return defiRepository.save(defi);
    }
    public void deleteDefi(Long id){
        defiRepository.deleteById(id);
    }
    public Defi getDefiById(Long id) {
        return defiRepository.findById(id).orElse(null);
    }
    public Defi updateDefi(Long id, Defi updatedDefi) {
        Defi existingDefi = defiRepository.findById(id).orElse(null);
        if (existingDefi != null) {
            existingDefi.setTitle(updatedDefi.getTitle());
            existingDefi.setDescription(updatedDefi.getDescription());
            existingDefi.setDifficulty(updatedDefi.getDifficulty());
            existingDefi.setScoreMax(updatedDefi.getScoreMax());
            return defiRepository.save(existingDefi);
        }
        return null;
    }
    public List<Defi> getAllDefis() {
        return defiRepository.findAll();
    }

    public List<Defi> getDefisByHackathonId(Long hackathonId) {
        return defiRepository.findByHackathonId(hackathonId);
    }
}
