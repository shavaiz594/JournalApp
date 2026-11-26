package ServiceTests;

import org.example.Journalapplication;
import org.example.Service.EmailService;
import org.example.Service.MonthlyReflectionService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = Journalapplication.class)
@Disabled
public class EmailServiceTest {
    @Autowired
    private MonthlyReflectionService  monthlyReflectionService;
    @Test
    public void testEmailService() {
        monthlyReflectionService.sendMonthlyReflection();
    }
}
