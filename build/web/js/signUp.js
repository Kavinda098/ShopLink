async function signUp() {
console.log("ok");
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    const user = {
        firstName: firstName,
        lastName: lastName,
        email: email,
        password: password,
        confirmPassword: confirmPassword
    }

    const userJson = JSON.stringify(user);

    const response = await fetch(
            "SignUp",
            {
                method: "POST",
                body: userJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {

        const json = await response.json();

        if (json.status) {
           //Rediract Page
           console.log("ok");
           window.location = "verification.html";
        } else {
            const m1 = document.getElementById("message1");
            const m2 = document.getElementById("message2");
            const m3 = document.getElementById("message3");
            const m4 = document.getElementById("message4");
            const m5 = document.getElementById("message5");


            const firstName = document.getElementById("firstName");
            const lastName = document.getElementById("lastName");
            const email = document.getElementById("email");
            const password = document.getElementById("password");
            const confirmPassword = document.getElementById("confirmPassword");

            if (json.message1) {
                m1.innerHTML = json.message1;
                m1.classList.remove("hidden");
                firstName.classList.add("is-invalid");
            } else {
                m1.classList.add("hidden");
                firstName.classList.remove("is-invalid");
                firstName.classList.remove("is-valid");
            }

            if (json.message2) {
                m2.innerHTML = json.message2;
                m2.classList.remove("hidden");
                lastName.classList.add("is-invalid");
            } else {
                m2.classList.add("hidden");
                lastName.classList.remove("is-invalid");
            }

            if (json.message3) {
                m3.innerHTML = json.message3;
                m3.classList.remove("hidden");
                email.classList.add("is-invalid");
            } else {
                m3.classList.add("hidden");
                email.classList.remove("is-invalid");
            }

//            if (json.message3) {
//                m3.innerHTML = json.message3;
//                m3.classList.remove("hidden");
//                email.classList.add("is-invalid");
//            } else {
//                m3.classList.add("hidden");
//                email.classList.remove("is-invalid");
//            }

            if (json.message4) {
                m4.innerHTML = json.message4;
                m4.classList.remove("hidden");
                password.classList.add("is-invalid");
            } else {
                m4.classList.add("hidden");
                password.classList.remove("is-invalid");
            }
             if (json.message5) {
                m5.innerHTML = json.message5;
                m5.classList.remove("hidden");
                confirmPassword.classList.add("is-invalid");
            } else {
                m5.classList.add("hidden");
                confirmPassword.classList.remove("is-invalid");
            }
        }
    }
}