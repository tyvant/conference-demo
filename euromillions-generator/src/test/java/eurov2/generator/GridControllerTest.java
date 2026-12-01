package eurov2.generator;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"generator.calibration-samples=20000", "popularity.weights.star-from10=-0.3"})
@AutoConfigureMockMvc
class GridControllerTest {

    @Autowired MockMvc mvc;
    @Autowired PopularityWeights weights;

    @Test
    void returnsGridsWithDisclaimer() throws Exception {
        mvc.perform(get("/api/grids").param("count", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grids", hasSize(3)))
                .andExpect(jsonPath("$.grids[0].numbers", hasSize(5)))
                .andExpect(jsonPath("$.grids[0].stars", hasSize(2)))
                .andExpect(jsonPath("$.disclaimer", containsString("même probabilité")))
                .andExpect(jsonPath("$.disclaimer", containsString("espérance de gain reste négative")));
    }

    @Test
    void rejectsTooManyGrids() throws Exception {
        mvc.perform(get("/api/grids").param("count", "51")).andExpect(status().is4xxClientError());
    }

    @Test
    void bindsWeightsFromConfiguration() {
        org.assertj.core.api.Assertions.assertThat(weights.getStarFrom10()).isEqualTo(-0.3);
        org.assertj.core.api.Assertions.assertThat(weights.getNumberUpTo31()).isEqualTo(0.113);
    }
}
