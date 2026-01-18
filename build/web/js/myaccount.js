window.addEventListener("load", async function () {
    loadUserData();

});

async function loadUserData() {

    const response = await fetch("MyAccount");

    if (response.ok) {
        //load User Data
        const responseJson = await response.json();
 console.log(responseJson);
        const profile1 = document.getElementById("profile1");
    const profile2 = document.getElementById("profile1");  
        document.getElementById("firstName").value = responseJson.firstName;
        document.getElementById("lastName").value = responseJson.lastName;
        document.getElementById("email").value = responseJson.email;
        document.getElementById("since").innerHTML = `Joined:${responseJson.since}`;
        document.getElementById("userName").innerHTML = responseJson.firstName + " " + responseJson.lastName;

  const timestamp = new Date().getTime(); // prevent cache
    profile1.src = `Profile-images/${responseJson.userId}/profileImages.png?ts=${timestamp}`;
    profile2.src = `Profile-images/${responseJson.userId}/profileImages.png?ts=${timestamp}`;
        console.log(responseJson.since);
        console.log(responseJson.firstName + " " + responseJson.lastName);


    } else {

    }
}

async function updateUser() {
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const currentPassword = document.getElementById("currentPassword").value;
    const newPassword = document.getElementById("newPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    const Updateuser = {
        firstName: firstName,
        lastName: lastName,
        currentPassword: currentPassword,
        newPassword: newPassword,
        confirmPassword: confirmPassword
    };

    const userJson = JSON.stringify(Updateuser);

    const response = await fetch(
            "MyAccount",
            {
                method: "POST",
                body: userJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {
        const responseJson = await response.json();
        if (responseJson.status == 1) {

            // const errorBox = document.getElementById("errorBox");

            // console.log(responseJson.message);
            //   errorBox.classList.remove("hidden");
            //   document.getElementById("errorMassage").innerHTML = responseJson.message;
            Swal.fire({
                toast: true,
                position: 'top-end', // Right top corner
                icon: 'error',
                title: responseJson.message,
                showConfirmButton: false,
                timer: 3000, // Auto close after 3 seconds
                timerProgressBar: true,
                didOpen: (toast) => {
                    toast.addEventListener('mouseenter', Swal.stopTimer)
                    toast.addEventListener('mouseleave', Swal.resumeTimer)
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md' // Optional: modern style tweaks
                }
            });


        } else if (responseJson.status == 2) {
            Swal.fire({
                toast: true,
                position: 'top-end', // Right top corner
                icon: 'error',
                title: responseJson.message,
                showConfirmButton: false,
                timer: 3000, // Auto close after 3 seconds
                timerProgressBar: true,
                didOpen: (toast) => {
                    toast.addEventListener('mouseenter', Swal.stopTimer)
                    toast.addEventListener('mouseleave', Swal.resumeTimer)
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md' // Optional: modern style tweaks
                }
            });

        } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title: "Successfully Updated",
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
            }).then(() => {
                // This runs after the toast closes
                window.location.reload();
            });


        }
    } else {

    }

}

async function saveimage() {
    const profileImg = document.getElementById("profileImage").files[0];
    const form = new FormData();
    form.append("profileImg", profileImg);
    const response = await fetch("SaveProfileImage",
            {
                method: "POST",
                body: form,
                header: {
                    "Content-Type": "application/json"
                }

            }
    );
    
    if(response.ok){
       const json = await response.json();
       
       if(json.status){
                    Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title: json.message,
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
            }).then(() => {
                // This runs after the toast closes
                window.location.reload();
            });
       }
    }
}

function showProfileImage(user_id){
   
    
}