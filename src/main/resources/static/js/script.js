document.addEventListener("DOMContentLoaded", function () { // Waits to fire the script until the entire HTML document has been loaded
    const form = document.getElementById("loginForm");

    form.addEventListener("submit", async function (event) {
        event.preventDefault(); // Prevents the default form submission behavior

        // Show the spinner
        spinner.style.display = "block";

        // Get server, username, and password from user entry
        const server = document.getElementById("server").value;
        const username = document.getElementById("username").value;
        const password = document.getElementById("password").value;

        // Create request payload
        const loginData = {
            server: server,
            username: username,
            password: password
        };

        try {
            // Send data to the API endpoint
            const response = await fetch("http://10.100.0.131:8080/wolffoldnewitemlookup/api/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            });

            // Convert the server's response to JSON
            const data = await response.json();

            if (response.ok) {
                // Store credentials - *** ideally, encrypt this in session storage ***
                sessionStorage.setItem("server", server);
                sessionStorage.setItem("username", username);
                sessionStorage.setItem("password", password);
                sessionStorage.setItem("token", data.token);
                sessionStorage.setItem("presto_token", data.presto_token);

                // Login success, display success message and show more data in console
                // alert("✅ Login successful.");
                console.log("Success:", data);

                // Redirect to the application page upon successful login
                window.location.href = "dashboard.html";
            } else {
                // Login failure, display failure message and show more data in console
                alert("Login Failed. Check server address and credentials and try again.");
                console.error("Login failed:", data)
            }
            
        } catch (error) {
            // Network error (server is down, etc.)
            alert("Network Error: Unable to communicate w/ the login controller endpoint.");
            console.error("Network error:", error);
        } 
        
        finally {
            // Hide the spinner
            spinner.style.display = "none";
        }
    });
});
