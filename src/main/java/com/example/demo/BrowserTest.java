package com.example.demo;

import java.awt.*;
import java.net.URI;

// Tests whether my system is capable of automatically opening a browser window upon running a Java program
public class BrowserTest {
    public static void main(String[] args) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI("http://google.com"));
                System.out.println("Browser opened successfully!");
            } else {
                System.out.println("Desktop API is not supported on this system.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
