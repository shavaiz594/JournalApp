package org.example.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.example.repository.journalrepo;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

@Service
public class MonthlyReflectionService {
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private ChatService chatService;
    @Value("${spring.mail.username}")
    private String senderEmail;
    @Autowired
    private JournalService journalService;
    @Scheduled(cron = "0 0 2 1 * *", zone = "Asia/Kolkata")
    public void sendMonthlyReflection() {
        List<UserEntry> users = userrepo.findAll();
        YearMonth previousMonth = YearMonth.now(
                ZoneId.of("Asia/Kolkata")
        ).minusMonths(1);

        LocalDate startDate = previousMonth.atDay(1);
        LocalDate endDate = previousMonth.plusMonths(1).atDay(1);
        String monthTitle = previousMonth.getMonth()
                .getDisplayName(
                        java.time.format.TextStyle.FULL,
                        java.util.Locale.ENGLISH
                ) + " " + previousMonth.getYear();
        for(UserEntry user : users) {
            if(!user.getEmail().isBlank() && !user.isSentimentAnalysis()){
                continue;
            }
            try{
                List<JournalEntry> journalEntries = journalService.findByDateRange(user.getId(), startDate, endDate);
                if(journalEntries.isEmpty()){
                    continue;
                }
                StringBuilder journalContext=new StringBuilder();
                for(JournalEntry entry : journalEntries) {
                    journalContext.append("Title: ")
                            .append(entry.getName())
                            .append("\nMood: ")
                            .append(entry.getMood())
                            .append("\nDate: ")
                            .append(entry.getDate())
                            .append("\nContent: ")
                            .append(entry.getContent())
                            .append("\n\n");
                }
                String context =journalContext.toString();
                String reflection= chatService.getMonthlyReflections(context, monthTitle);
                String emailContent=buildEmailHtml(monthTitle, reflection);
                sendReflectionMail(user.getEmail(),monthTitle,emailContent);
            }catch(Exception e){
                throw new RuntimeException("Failed to send monthly reflection", e);
            }
        }
    }
    private String buildEmailHtml(String monthTitle, String reflection) {

        String safeReflection = reflection
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");

        return """
            <!DOCTYPE html>
            <html>
            <body style="margin:0;background:#f5f1e8;padding:30px;
                         font-family:Georgia,serif;color:#342f29;">
              <div style="max-width:650px;margin:auto;background:#fffdf8;
                          padding:40px;border:1px solid #e6ddcd;">

                <p style="letter-spacing:3px;color:#71836c;font-size:12px;">
                  ECHOINK · YOUR PERSONAL ARCHIVE
                </p>

                <hr style="border:0;border-top:1px solid #e5dccd;">

                <h1 style="font-size:38px;font-weight:normal;">
                  %s, <i>remembered.</i>
                </h1>

                <p style="color:#8b7652;font-style:italic;">
                  Some moments deserve to be revisited.
                </p>

                <div style="font-size:16px;line-height:1.9;margin-top:30px;">
                  %s
                </div>

                <hr style="border:0;border-top:1px solid #e5dccd;
                           margin-top:35px;">

                <p style="font-style:italic;color:#8b7652;">
                  Every page you write is a part of who you are becoming.
                </p>

                <p>— Keeper of Echoes</p>

                <p style="text-align:center;color:#918675;font-size:12px;
                          margin-top:35px;">
                  A monthly letter from EchoInk
                </p>
              </div>
            </body>
            </html>
            """.formatted(monthTitle, safeReflection);
    }
    public void sendReflectionMail(String to, String monthTitle, String htmlContent) {

        try {
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(senderEmail);
            helper.setTo(to);
            helper.setSubject("Your " + monthTitle + " Reflection | EchoInk");
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send monthly reflection email", e);
        }
    }
}
