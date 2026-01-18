async function signout() {
    const response = await fetch("SignOut");
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            // Clear sessionStorage before redirecting
            sessionStorage.clear();
            window.location = "index.html";
        } else {
            sessionStorage.clear();
            window.location.reload();
        }
    } else {
        console.log("Logout Failed");
    }
}
