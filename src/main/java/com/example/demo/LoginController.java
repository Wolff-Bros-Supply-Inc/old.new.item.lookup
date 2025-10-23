package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ibm.as400.access.AS400;
import com.ibm.as400.access.AS400SecurityException;
import com.ibm.as400.access.ConnectionDroppedException;
import com.ibm.as400.access.ServerStartupException;
import io.jsonwebtoken.io.IOException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    @SuppressWarnings("deprecation")
    @PostMapping("/login")
    // Get the credentials from the fetch request in script.js
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String server = credentials.get("server");
        String username = credentials.get("username");
        String password = credentials.get("password");
        String presto_token = credentials.get("presto_token");

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Authentication successful",
            "presto_token", presto_token
        ));

        /*
        // Attempt authentication to the AS400 using the above credentials
        try (AS400 as400 = new AS400(server, username, password)) {
            as400.connectService(AS400.COMMAND);

            // Return ok status, indicating to script.js that the login attempt was successful
            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Authentication successful",
                "presto_token", presto_token
            ));

        // Series of catch statements if the login didn't work for whatever reason - these don't actually get very granular due to current IBM i limitations
        } catch (AS400SecurityException e) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "status", "failed",
                    "error", "Invalid credentials",
                    "message", "The username or password is incorrect. Please try again."
                ));

        } catch (ConnectionDroppedException e) {
            return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                    "status", "failed",
                    "error", "Connection lost",
                    "message", "The connection to the IBM i server was lost. Please check your network and try again."
                ));

        } catch (ServerStartupException e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "status", "failed",
                    "error", "Server issue",
                    "message", "The IBM i server is not accepting connections at this time. Please try again later."
                ));

        } catch (IOException e) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                    "status", "failed",
                    "error", "Invalid server address",
                    "message", "The server address is incorrect or the server is unreachable. Please check the address and try again."
                ));

        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "status", "failed",
                    "error", "Unexpected error",
                    "message", "An unexpected error occurred. Please contact support if the issue persists.",
                    "details", e.getMessage()
                ));
        }
        */
    }
}