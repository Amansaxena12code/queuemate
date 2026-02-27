package com.example.queuemate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.queuemate.entity.Customer;
import com.example.queuemate.entity.QueueToken;
import com.example.queuemate.repository.CustomerRepository;
import com.example.queuemate.repository.QueueTokenRepository;

@Controller
public class QueueController {

    @Autowired
    private CustomerRepository repository;

    @Autowired
    private QueueTokenRepository tokenRepository;

    // ================= REGISTER =================
    @PostMapping("/register")
    public String register(Customer customer) {
        repository.save(customer);
        return "redirect:/customer-login.html";
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password) {

        Customer customer = repository.findByEmailAndPassword(email, password);

        if (customer != null) {
            return "redirect:/dashboard.html";
        } else {
            return "redirect:/customer-login.html";
        }
    }

    // ================= GENERATE TOKEN =================
    @PostMapping("/generate-token")
    @ResponseBody
    public String generateToken() {

        int nextNumber = (int) (tokenRepository.count() + 101);

        QueueToken token = new QueueToken();
        token.setTokenNumber(nextNumber);
        token.setStatus("WAITING");

        tokenRepository.save(token);

        return String.valueOf(nextNumber);
    }

    // ================= CALL NEXT TOKEN (STAFF) =================
    @PostMapping("/call-next")
@ResponseBody
public String callNext() {

    // Step 1: Mark current SERVING as DONE
    QueueToken currentServing = tokenRepository
            .findFirstByStatusOrderByTokenNumberAsc("SERVING");

    if (currentServing != null) {
        currentServing.setStatus("DONE");
        tokenRepository.save(currentServing);
    }

    // Step 2: Get next WAITING token
    QueueToken nextToken = tokenRepository
            .findFirstByStatusOrderByTokenNumberAsc("WAITING");

    if (nextToken != null) {
        nextToken.setStatus("SERVING");
        tokenRepository.save(nextToken);
        return String.valueOf(nextToken.getTokenNumber());
    }

    return "No Tokens";
}

    // ================= GET CURRENT TOKEN =================
    @GetMapping("/current-token")
    @ResponseBody
    public String getCurrentToken() {

        QueueToken serving = tokenRepository
                .findFirstByStatusOrderByTokenNumberAsc("SERVING");

        if (serving != null) {
            return String.valueOf(serving.getTokenNumber());
        }

        return "None";
    }
    // ================= FORGOT PASSWORD =================
@PostMapping("/forgot-password")
public String forgotPassword(@RequestParam String email,
                             @RequestParam String newPassword) {

    Customer customer = repository.findByEmail(email);

    if (customer != null) {
        customer.setPassword(newPassword);
        repository.save(customer);
        return "redirect:/customer-login.html?reset=success";
    } else {
        return "redirect:/forgot-password.html?error=emailnotfound";
    }
}
}
