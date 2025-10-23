document.addEventListener("DOMContentLoaded", function () { // Waits to fire the script until the entire HTML document has been loaded
    const form = document.getElementById("lookupForm");
    const spinner = document.getElementById("spinner");
    const productImage = document.getElementById("productImage");
    const imageBox = document.querySelector(".image-box");

    form.addEventListener("submit", async function (event) {
        event.preventDefault(); // Prevents the default form submission behavior

        // Show the spinner
        spinner.style.display = "block";

        // Retrieve stored credentials
        const server = sessionStorage.getItem("server");
        const username = sessionStorage.getItem("username");
        const password = sessionStorage.getItem("password");
        const token = sessionStorage.getItem("token");

        // Get lookup number from user entry and validate that the user actually entered a number to lookup
        const lookupNumber = document.getElementById("lookupNumber").value;
        if (!lookupNumber) {
            alert("Please enter an item number.");
            spinner.style.display = "none"; // Hide the spinner
            return;
        }

        // If the user reached the item lookup page without being logged in, this code forces them back to the login screen
        if (!server || !token) {
            alert("You are not logged in. Please log in first.");
            window.location.href = "index.html";
            return;
        }
        
        try {
            // Send data to the API endpoint
            const response = await fetch("http://10.100.0.131:8080/wolffoldnewitemlookup/api/lookup", {
                method: "POST",
                headers: { 
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + token 
                },
                body: JSON.stringify({ 
                    lookupNumber: lookupNumber,
                    username: username,
                    password: password,
                    server: server
                })
            });

            // Convert the server's response to JSON
            const data = await response.json();
            console.log("Server Response:", data);

            if (response.ok) {
                // Retrieve the response data from the lookup controller
                document.getElementById("oldItemNumbers").textContent = data.oldItemNumbers;
                document.getElementById("currentItemNumber").textContent = data.currentItemNumber;
                document.getElementById("shortItemNumber").textContent = data.shortItemNumber;
                document.getElementById("itemDescription").textContent = data.itemDescription;

                // Set the src attribute of the img element and display it
                productImage.src = data.imagePath;
                productImage.style.display = "block";

                // Display the image box
                imageBox.style.display = "flex";

            } else {
                // Lookup failure, display failure message
                alert("Lookup failed: " + (data.message || "Unknown error."));
            }

        } catch (error) {
            // Network error (can't communicate w/ the lookup controller endpoint, etc.)
            alert("Network error: Unable to communicate w/ the lookup controller endpoint.");
            console.error("Lookup error:", error);
        } 
        
        finally {
            // Hide the spinner
            spinner.style.display = "none";
        }
    });
});