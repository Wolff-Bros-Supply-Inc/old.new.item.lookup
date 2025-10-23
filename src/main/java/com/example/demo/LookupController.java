package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LookupController {
    
    @SuppressWarnings("null")
    @PostMapping("/lookup")
    // Get the request payload from the fetch request in dashboard.js (containing lookup information and the session token)
    public ResponseEntity<?> lookupItem(@RequestBody Map<String, String> payload, @RequestHeader("Authorization") String token) {
        try {
            // Extract the item number from the request body JSON
            String lookupNumber = payload.get("lookupNumber").trim().toUpperCase();
            String server = payload.get("server");
            String username = payload.get("username");
            String password = payload.get("password");

            // Returns an error if the API call does not contain a user-entered item number
            if (lookupNumber == null || lookupNumber.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                        "status", "error",
                        "message", "Item number is required"
                ));
            }

            // Initializes result variables
            Set<String> oldItemNumbers = new HashSet<>(); // Use a Set to ensure uniqueness
            String currentItemNumber = null;
            String shortItemNumber = null;
            String itemDescription = null;
            String imagePath = "https://wolffbros.com/content/products/images/thumb/";
            
            Class.forName("com.ibm.as400.access.AS400JDBCDriver");

            // Establishes connection to IBM i (user entered server address) - *** we should be able to change this to authenticate using just the session token but work is needed on the IBM i side ***
            try (Connection conn = DriverManager.getConnection("jdbc:as400://" + server, username, password)) {
                // Builds all the SQL queries to be used below
                String firstItemQuery = "SELECT IMITM, IMLITM, IMDSC1 FROM WBSPROJDE.F4101 WHERE IMLITM = UPPER(?)";
                String secondItemQuery = "SELECT SLITM, SLDSC1, SLLITM FROM WEEKLY.F42199 WHERE SLLITM = UPPER(?)";
                String thirdItemQuery = "SELECT IMITM, IMLITM, IMDSC1 FROM WBSPROJDE.F4101 WHERE IMITM = UPPER(?)";
                String fourthItemQuery = "SELECT SLLITM, SLDSC1 FROM WEEKLY.F42199 WHERE SLITM = UPPER(?)";
                String imageQuery = "SELECT PIMGNAME FROM WBSPROJDE.F55WB41IMG WHERE PITM = (?)";
                
                // Check master for user entered item # - if found, store item #, description, and short item #
                try (PreparedStatement stmt1 = conn.prepareStatement(firstItemQuery)) {
                    stmt1.setString(1, lookupNumber);
                    try (ResultSet rs1 = stmt1.executeQuery()) {
                        while (rs1.next()) { // Iterates over all results

                            if (currentItemNumber == null) { // Set these only once 
                                currentItemNumber = rs1.getString("IMLITM");
                                shortItemNumber = rs1.getString("IMITM");
                                itemDescription = rs1.getString("IMDSC1");
                            }
                        }
                    }
                }

                // If item was not found in master, check history for user entered item # - if found store short item # only
                if (shortItemNumber == null) {
                    try (PreparedStatement stmt2 = conn.prepareStatement(secondItemQuery)) {
                        stmt2.setString(1, lookupNumber);
                        try (ResultSet rs2 = stmt2.executeQuery()) {
                            while (rs2.next()) {
                                //currentItemNumber = rs2.getString("SLLITM");
                                shortItemNumber = rs2.getString("SLITM");
                                //itemDescription = rs2.getString("SLDSC1");
                            }
                        }
                    }

                    // Use short item number from history to look for item in master - if found, store item #, description, and short item #
                    try (PreparedStatement stmt3 = conn.prepareStatement(thirdItemQuery)) {
                        stmt3.setString(1, shortItemNumber);
                        try (ResultSet rs3 = stmt3.executeQuery()) {
                            while (rs3.next()) {
                                if (currentItemNumber == null) { // Set these only once 
                                    currentItemNumber = rs3.getString("IMLITM");
                                    shortItemNumber = rs3.getString("IMITM");
                                    itemDescription = rs3.getString("IMDSC1");
                                }
                            }
                        }
                    }
                }

                // If the item was found in item master or item history, read item history by short item #, and build the list of historical item numbers for that item
                if (shortItemNumber != null) {
                    try (PreparedStatement stmt4 = conn.prepareStatement(fourthItemQuery)) {
                        stmt4.setString(1, shortItemNumber);
                        try (ResultSet rs4 = stmt4.executeQuery()) {
                            while (rs4.next()) {
                                if (itemDescription == null) {
                                    itemDescription = rs4.getString("SLDSC1");
                                }

                                String oldItem = rs4.getString("SLLITM");

                                // Only add to oldItemNumbers if it's not null, not empty, and not the current item number
                                if (oldItem != null && !oldItem.trim().isEmpty() && !oldItem.trim().equalsIgnoreCase(currentItemNumber.trim())) {
                                    oldItemNumbers.add(oldItem.trim());
                                }
                            }
                        }
                    }
                }

                // Tries to search for an image based on the short item number - displays a standard Wolff logo if no associated image is found
                try (PreparedStatement stmt8 = conn.prepareStatement(imageQuery)) {
                    stmt8.setString(1, shortItemNumber);
                    try (ResultSet rs8 = stmt8.executeQuery()) {
                        boolean imageFound = false;
                        while (rs8.next()) {
                            String imageName = rs8.getString("PIMGNAME");
                            if(imageName != null && imagePath == "https://wolffbros.com/content/products/images/thumb/") {
                                imagePath += imageName;
                                imageFound = true;
                            }
                        }
                        if (!imageFound) {
                            imagePath = "https://wolffbros.com/graphics/header_logo.png";
                        }
                    }
                }

                // Error if no product is located in master or item history for the user entered number
                if (shortItemNumber == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "status", "error",
                        "message", "Item not found"
                    ));
                }

                // Format old item numbers as a single string with proper spacing and punctuation
                String formattedOldItemNumbers = String.join(", ", oldItemNumbers);
    
                // Response body
                return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "oldItemNumbers", formattedOldItemNumbers,
                    "currentItemNumber", currentItemNumber.trim(),
                    "shortItemNumber", shortItemNumber.trim(),
                    "itemDescription", itemDescription.trim(),
                    "imagePath",  imagePath
                ));

            // Catch statement for if IBM i authentication fails
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", "error",
                    "message", "Error retrieving item data",
                    "errorDetails", e.getMessage()
                ));
            }
        
        // Catch statement for if token validation fails
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", "failed",
                "error", "Invalid token",
                "message", "Token validation failed."
            ));
        }
    }
}