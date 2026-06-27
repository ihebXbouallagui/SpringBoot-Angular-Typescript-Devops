package hackathon.gestion.hackathon.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import hackathon.gestion.hackathon.model.Hackathon;
import hackathon.gestion.hackathon.service.HackathonService;
import lombok.RequiredArgsConstructor;
import java.time.LocalDate;


@RestController
@RequestMapping("/hackathons")
@RequiredArgsConstructor
public class HackathonController {

    private final HackathonService hackathonService ;

   
    @PostMapping("/createHackathon")
   public Hackathon createHackathon(@RequestBody Hackathon hackathon) {
        Hackathon createdHackathon = hackathonService.createHackathon(hackathon);
        return createdHackathon;
    }

    @DeleteMapping("/{id}")
    public void deleteHackathon(@PathVariable Long id) {
      hackathonService.deleteHackathon(id);
   }

   @PutMapping("/{id}")
public Hackathon updateHackathon(
        @PathVariable Long id,
        @RequestBody Hackathon hackathonRequest){
    return hackathonService.updateHackathon(id, hackathonRequest);
}

    @GetMapping("/{id}")
    public Hackathon getHackathonById(@PathVariable Long id) {
        return hackathonService.getHackathonById(id);   
    }
    @GetMapping("/all")
    public List<Hackathon> getAllHackathons() {
        return hackathonService.getAllHackathons();
    }
    
}
