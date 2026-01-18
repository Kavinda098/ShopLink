async function signIn() {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    if (!email || !password) {
        Swal.fire({
            icon: 'warning',
            title: 'Missing Fields',
            text: 'Please enter both email and password.',
            toast: true,
            position: 'top-end',
            timer: 3000,
            showConfirmButton: false
        });
        return;
    }

    const data = {
        email: email,
        password: password
    };

    try {
        const response = await fetch("AdminSignin", {
            method: "POST",
            body: JSON.stringify(data),
            headers: {
                "Content-Type": "application/json"
            }
        });

        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                // Successful login
                window.location.href = json.redirect || "sellerdashboard.html";
            } else {
                // Login failed
                Swal.fire({
                    toast: true,
                    position: 'top-end',
                    icon: 'error',
                    title: json.message || "Login failed",
                    showConfirmButton: false,
                    timer: 3000,
                    timerProgressBar: true,
                    didOpen: (toast) => {
                        toast.addEventListener('mouseenter', Swal.stopTimer);
                        toast.addEventListener('mouseleave', Swal.resumeTimer);
                    },
                    customClass: {
                        popup: 'rounded-lg text-sm shadow-md'
                    }
                });
            }
        } else {
            console.error("HTTP Error:", response.status);
        }
    } catch (error) {
        console.error("Network error:", error);
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: 'Please try again later.',
            toast: true,
            position: 'top-end',
            timer: 3000,
            showConfirmButton: false
        });
    }
}
