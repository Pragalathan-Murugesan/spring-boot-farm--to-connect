package com.example.spring_boot_learning.controller;

import com.example.spring_boot_learning.config.ApiResponse;
import com.example.spring_boot_learning.dto.LoginDto;
import com.example.spring_boot_learning.dto.UserDto;
import com.example.spring_boot_learning.service.UserDetailsService;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserDetailsService userDetailsService;

    @PostMapping("/signup")
    private ResponseEntity<ApiResponse> signUp(@Valid @RequestBody UserDto userDto){
       return userDetailsService.signUp(userDto);
    }

    @PostMapping("/login")
    private ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginDto loginDto){
        return userDetailsService.login(loginDto);
    }

    @RequestMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out");
    }

//    @PostMapping("/login")
//    public String generateText(@RequestBody PromptRequest request) {
//        try {
//            Criteria<String, String> criteria = Criteria.builder()
//                    .setTypes(String.class, String.class)
//                    .optModelPath(Paths.get("src/main/resources/my_model/my_model.pt"))  // <- FULL PATH TO .pt FILE
//                    .optTranslator(new CustomTranslator())
//                    .optEngine("PyTorch")
//                    .build();
//
//
//            try (ZooModel<String, String> model = criteria.loadModel();
//                 Predictor<String, String> predictor = model.newPredictor()) {
//                String response = predictor.predict(request.getPrompt());
//                return "{\"response\": \"" + response.replace("\"", "'") + "\"}";
//            } catch (ModelNotFoundException e) {
//                throw new RuntimeException(e);
//            } catch (MalformedModelException e) {
//                throw new RuntimeException(e);
//            }
//        } catch (IOException | TranslateException e) {
//            e.printStackTrace();
//            return "{\"response\": \"Error: " + e.getMessage() + "\"}";
//        }
//    }


}
