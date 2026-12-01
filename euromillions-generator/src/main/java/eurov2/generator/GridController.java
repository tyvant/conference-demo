package eurov2.generator;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grids")
public class GridController {

    static final String DISCLAIMER = "Ces grilles ont exactement la même probabilité de gagner que n'importe quelle autre "
            + "(1 sur 139 838 160 pour le jackpot). Elles visent seulement à réduire le nombre de co-gagnants, "
            + "donc le partage du gain, en cas de victoire. L'espérance de gain reste négative.";

    private final GridGenerator generator;

    public GridController(GridGenerator generator) {
        this.generator = generator;
    }

    public record GridsResponse(List<ScoredGrid> grids, double threshold, String disclaimer) {}

    @GetMapping
    public GridsResponse generate(@RequestParam(defaultValue = "1") @Min(1) @Max(50) int count) {
        return new GridsResponse(generator.generate(count), generator.threshold(), DISCLAIMER);
    }
}
