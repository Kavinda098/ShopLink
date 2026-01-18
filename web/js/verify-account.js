async function verification() {

    const verification_code = document.getElementById("verificationCode").value;

    const verification = {
        verifycode: verification_code

    }

    const verificationJson = JSON.stringify(verification);
    const response = await fetch(
            "VerificationAccount",
            {
                method: "POST",
                body: verificationJson,

                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {
        const responseJson = await response.json();
        const verificationHidden = document.getElementById("verificationHidden");
        const profile = document.getElementById("dropdownAvatarNameButton");

        if (responseJson.status) { // make sure backend sends "status" correctly

            // Save login state
            
            sessionStorage.setItem("isLoggedIn", "true");
            sessionStorage.setItem("firstName", responseJson.firstName);
            sessionStorage.setItem("lastName", responseJson.lastName);
           sessionStorage.setItem("userType", responseJson.UserType);

           console.log(responseJson.firstName);
            // Redirect
            window.location = "index.html";

        } else {
            document.getElementById("errorMessage").innerHTML = responseJson.message;
        }

    } else {
        document.getElementById("errorMessage").innerHTML = "Verification failed. Please try again";

    }
}