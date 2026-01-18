
window.addEventListener("load", async function () {



    const response = await fetch("MyAccount");

    if (response.ok) {
        //load User Data
        const responseJson = await response.json();
        console.log("indexProfile");
        const profile1 = document.getElementById("index_profileImage");
const profile2 = document.getElementById("profile1");  
        const timestamp = new Date().getTime(); // prevent cache
        
       
        profile1.src = `Profile-images/${responseJson.userId}/profileImages.png?ts=${timestamp}`;
            profile2.src = `Profile-images/${responseJson.userId}/profileImages.png?ts=${timestamp}`;

        console.log(responseJson.since);
        console.log(responseJson.firstName + " " + responseJson.lastName);


    } else {

    }

});