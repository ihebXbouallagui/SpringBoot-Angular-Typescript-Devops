package hackathon.gestion.hackathon.controller;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import hackathon.gestion.hackathon.model.Defi;
import hackathon.gestion.hackathon.service.HackathonService;
import hackathon.gestion.hackathon.service.DefiService;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/hackathons/defis")
@RequiredArgsConstructor
public class DefiController {
    
       private final HackathonService hackathonService ;
       private final DefiService defiService ;
    
    @GetMapping
    public List<Defi> getAllDefis() {
        return defiService.getAllDefis();
    }
    @PostMapping("/createDefi")
    public Defi createDefi(@RequestBody Defi defiRequest){
        Defi createdDefi = defiService.createDefi(defiRequest);
        return createdDefi;
    }   
    @DeleteMapping("/{id}")
    public void deleteDefi(@PathVariable Long id) {
        defiService.deleteDefi(id);
    }
    @GetMapping("/{id}")
    public Defi getDefiById(@PathVariable Long id) {
        return defiService.getDefiById(id); 
    }
    @GetMapping("/hackathon/{hackathonId}")
    public List<Defi> getDefisByHackathon(@PathVariable Long hackathonId) {
        return defiService.getDefisByHackathonId(hackathonId);
    }
    @PutMapping("/{id}")
    public Defi updateDefi(@PathVariable Long id, @RequestBody Defi defiRequest) {
            Defi updatedDefi = defiService.updateDefi(id, defiRequest);
            return updatedDefi;
}


}