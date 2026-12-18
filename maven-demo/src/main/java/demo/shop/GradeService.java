package demo.shop;

import org.springframework.stereotype.Service;

@Service
public class GradeService {

    // CC = 3. Tests cover only 95 and 70, so "F" is never executed.
    public String grade(int score) {
        if (score >= 90) return "A";
        if (score >= 50) return "B";
        return "F";
    }
}
