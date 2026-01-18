//catergory adding section
async function addCatergory() {
    const categoryName = document.getElementById("categoryName").value;

    const data = {
        categoryName: categoryName
    }

    const jsonData = JSON.stringify(data);
    const response = await fetch("AddCatergory",
            {
                method: "POST",
                body: jsonData,
                header: {
                    "Content-Type": "application/json"
                }
            });

    if (response.ok) {
        const json = await response.json();

        if (json.Status) {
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

                window.location.reload();
            });
        } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'error',
                title: json.message,
                showConfirmButton: false,
                timer: 3000,
                timerProgressBar: true,
                didOpen: (toast) => {
                    toast.addEventListener('mouseenter', Swal.stopTimer)
                    toast.addEventListener('mouseleave', Swal.resumeTimer)
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md'
                }
            });

        }
    }
}
//catergory adding section

//brand adding section
async function addBrand() {
    const brandName = document.getElementById("brandName").value;

    const data = {
        brandName: brandName
    }

    const jsonData = JSON.stringify(data);
    const response = await fetch("AddBrand",
            {
                method: "POST",
                body: jsonData,
                header: {
                    "Content-Type": "application/json"
                }
            });

    if (response.ok) {
        const json = await response.json();

        if (json.Status) {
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

                window.location.reload();
            });
        } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'error',
                title: json.message,
                showConfirmButton: false,
                timer: 3000,
                timerProgressBar: true,
                didOpen: (toast) => {
                    toast.addEventListener('mouseenter', Swal.stopTimer)
                    toast.addEventListener('mouseleave', Swal.resumeTimer)
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md'
                }
            });

        }
    }
}
//brand adding section

//Model adding section
window.addEventListener("load", async function () {
    const response = await fetch("LoadProductData");

    if (response.ok) {
        const json = await response.json();
        const select = document.getElementById("modelBrand");


        json.brandList.forEach(item => {
            const option = document.createElement("option");
            option.textContent = item.name; // 
            option.value = item.id;
            select.appendChild(option);
        });
    }




});

//Insert New Model
async function addModel() {
    const modelName = document.getElementById("modelName").value;
    const brandName = document.getElementById("modelBrand").value;

    const data = {
        modelName: modelName,
        brandName: brandName
    }
    const jsonData = JSON.stringify(data);
    const response = await fetch("InsertNewModel",
            {
                method: "POST",
                body: jsonData,
                header: {
                    "Content-Type": "application/json"
                }


            }
    );


    if (response.ok) {
        const json = await response.json();
        if (json.status) {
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

                window.location.reload();
            });
        } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'error',
                title: json.message,
                showConfirmButton: false,
                timer: 3000,
                timerProgressBar: true,
                didOpen: (toast) => {
                    toast.addEventListener('mouseenter', Swal.stopTimer)
                    toast.addEventListener('mouseleave', Swal.resumeTimer)
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md'
                }
            });
        }
    }

}


//Insert New Model

//Model adding section