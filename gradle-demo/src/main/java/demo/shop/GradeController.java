package demo.shop;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    // CC = 1, no tests: trivial code stays low even at 0% coverage.
    @GetMapping("/grade/{score}")
    public String grade(@PathVariable int score) {
        return gradeService.grade(score);
    }
}
