package com.example.userservicefeb25.services;

import com.example.userservicefeb25.dtos.SendEmailDto;
import com.example.userservicefeb25.models.Token;
import com.example.userservicefeb25.models.User;
import com.example.userservicefeb25.repositories.TokenRepository;
import com.example.userservicefeb25.repositories.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserRepository userRepository;
    private TokenRepository tokenRepository;// Assuming you have a TokenRepository for managing tokens
    private KafkaTemplate<String, String> kafkaTemplate; //Key -> Topic, Value -> Event
    private ObjectMapper objectMapper;

    public UserServiceImpl(BCryptPasswordEncoder bCryptPasswordEncoder,
                           UserRepository userRepository, TokenRepository tokenRepository,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public Token login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);

        // Check if the user exists
        if (optionalUser.isEmpty()) {
            return null; // User not found
        }

        // Validate the password using BCryptPasswordEncoder
        User user = optionalUser.get();

        if(!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            return null; // Invalid password
        }

        // If the user exists and the password is valid, create a new Token
        Token token = new Token();
        token.setValue(RandomStringUtils.randomAlphanumeric(128)); // Generate a random token value
        token.setUser(user);

        // Set the expiry date for the token (e.g., 30 days from now)
        LocalDate localDate = LocalDate.now().plusDays(30);
        Date expiryDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        token.setExpiryAt(expiryDate);

        // Save the token to the database (you would typically have a TokenRepository for this) and return it

        return tokenRepository.save(token);
    }

    @Override
    public User signUp(String name, String email, String password) {
        // Here you would typically create a new User object, set its properties,
        // and then save it to the database using a repository.

        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Encrypt the password using BCryptPasswordEncoder library before saving it
        user.setPassword(bCryptPasswordEncoder.encode(password));


        //Push an event to Kafka which "EmailService" will read and send a Welcome email to the user.

        //Create an event(sendEmail)
        SendEmailDto emailDto = new SendEmailDto();
        emailDto.setSubject("Welcome to Scaler!!");
        emailDto.setBody("Happy to have you onboard.");
        emailDto.setEmail(email);

        //Push an event(sendEmail) to Kafka
        try {
            kafkaTemplate.send(
                    "sendEmail",
                    objectMapper.writeValueAsString(emailDto)
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }


        return userRepository.save(user);
    }

    @Override
    public User validateToken(String tokenValue) {
        //Token value should be present in the DB, deleted should be falseAdd commentMore actions
        // and expiry time > current time

        Optional<Token> optionalToken = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                tokenValue,
                false,
                new Date()
        );

        if (optionalToken.isEmpty()) {
            return null; // Token not found or invalid
        }

        return optionalToken.get().getUser(); // Return the associated user

    }

    @Override
    public Boolean logout(String tokenValue) {
        // Find the token by its value
        Optional<Token> optionalToken = tokenRepository.findByValueAndDeletedAndExpiryAtGreaterThan(
                tokenValue,
                false,
                new Date()
        );

        if(optionalToken.isEmpty()) {
            return false; // Token not found or invalid
        }

        Token token = optionalToken.get();

        // Mark the token as deleted
        token.setDeleted(true);

        // Save the updated token back to the repository
        tokenRepository.save(token);

        return true;
    }
}
