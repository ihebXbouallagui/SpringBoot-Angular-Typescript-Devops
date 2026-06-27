package hackathon.gestion.hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;
import hackathon.gestion.hackathon.model.Hackathon;
import hackathon.gestion.hackathon.repository.HackathonRepository;
import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor

public class HackathonService {
 
    private final HackathonRepository hackathonRepository ;

    public Hackathon createHackathon(Hackathon hackathon) {
        return hackathonRepository.save(hackathon);
    }
    public Hackathon getHackathonById(Long id) {
        return hackathonRepository.findById(id).orElse(null);
    }
    public void deleteHackathon(Long id) {
        hackathonRepository.deleteById(id);
    }
    public Hackathon updateHackathon(Long id, Hackathon updatedHackathon) {
        Hackathon existingHackathon = hackathonRepository.findById(id).orElse(null);
        if (existingHackathon != null) {
            existingHackathon.setName(updatedHackathon.getName());
            existingHackathon.setDescription(updatedHackathon.getDescription());
            existingHackathon.setStartDate(updatedHackathon.getStartDate());
            existingHackathon.setEndDate(updatedHackathon.getEndDate());
            existingHackathon.setReward(updatedHackathon.getReward());
            if (updatedHackathon.getType() != null) {
                existingHackathon.setType(updatedHackathon.getType());
            }
            return hackathonRepository.save(existingHackathon);
        }
        return null;
    }
    public List<Hackathon> getAllHackathons() {
        return hackathonRepository.findAll();
    }
}