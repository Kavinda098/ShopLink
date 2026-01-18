async function signIn() {

    const email = document.getElementById("signinEmail").value;
    const password = document.getElementById("signinPassword").value;

    const user = {
        email: email,
        password: password
    }

    const userJson = JSON.stringify(user);

    const response = await fetch(
            "SignIn",
            {
                method: "POST",
                body: userJson,

                header: {
                    "Content-Type": "applicatio/json"
                }
            }
    );

    if (response.ok) {

        const responseJSON = await response.json();

        if (responseJSON.status) {
            console.log("verify");
            if (responseJSON.message === "1") {

                window.location = "verification.html";
            } else {

                    console.log("user");
            
//                    sessionStorage.setItem("isLoggedIn", "true");
//                     sessionStorage.setItem("userStatus", responseJSON.userStatus);
//                    sessionStorage.setItem("firstName", responseJSON.firstName);
//                    sessionStorage.setItem("lastName", responseJSON.lastName);
//                    sessionStorage.setItem("userType", responseJSON.UserType);


                    window.location = "index.html";
               
            }

        } else {
            const m1 = document.getElementById("messageSign1");
            const m2 = document.getElementById("messageSign2");
            const email = document.getElementById("signinEmail");
            const password = document.getElementById("signinPassword");


            if (responseJSON.message1) {
                m1.innerHTML = responseJSON.message1;
                m1.classList.remove("hidden");
                email.classList.add("is-invalid");
            } else {
                m1.classList.add("hidden");
                email.classList.remove("is-invalid");
                email.classList.remove("is-valid");
            }

            if (responseJSON.message2) {
                m2.innerHTML = responseJSON.message2;
                m2.classList.remove("hidden");
                password.classList.add("is-invalid");
            } else {
                m2.classList.add("hidden");
                password.classList.remove("is-invalid");
            }


        }

    } else {

        document.getElementById("message").innerHTML = "Sign in failed. Please try again";

    }
}


