function loadData() {
    console.log("loadData");
    laodCity();
    laodProvince();
    loadAddress();
}

async function laodCity() {
    const response = await fetch("LoadCity");
    if (response.ok) {
        const json = await response.json();

        const citySelecter = document.getElementById("citySelecter");
        json.forEach(city => {
            let option = document.createElement("option");
            option.innerHTML = city.city_name;
            option.value = city.id;
            citySelecter.appendChild(option);
        });
    }
}

async function laodProvince() {
    const response = await fetch("LoadProvince");
    if (response.ok) {
        const json = await response.json();

        const provinceSelecter = document.getElementById("selectProvince");
        json.forEach(province => {
            let option = document.createElement("option");
            option.innerHTML = province.province_name;
            option.value = province.id;
            provinceSelecter.appendChild(option);
        });
    }
}

async function saveData() {
    const line_1 = document.getElementById("address-line1").value;
    const line_2 = document.getElementById("address-line2").value;
    const mobile = document.getElementById("mobile").value;
    const city = document.getElementById("citySelecter").value;
    const province = document.getElementById("selectProvince").value;
    const postal_code = document.getElementById("postal_code").value;

    const address = {
        line_1,
        line_2,
        mobile,
        city,
        province,
        postal_code
    };

    const addressJson = JSON.stringify(address);
    const response = await fetch("AddressInsert", {
        method: "POST",
        body: addressJson,
        headers: {
            "Content-Type": "application/json"
        }
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
         Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title: "Address Inserted",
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
                loadAddress();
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
                customClass: { popup: 'rounded-lg text-sm shadow-md' }
            });
        }
    }
}

async function loadAddress() {
    const response = await fetch("AddressInsert");

    if (response.ok) {
        const json = await response.json();

        const address_main = document.getElementById("address-list");
        address_main.innerHTML = "";

        json.productList.forEach(item => {
            let addressDesign = `
            <div class="address-card border border-gray-300 rounded-md p-4">
                <p class="text-black">Name: <span>${item.user.first_name}</span></p>
                <p class="text-black">Mobile: <span>${item.mobile}</span></p>
                <p class="text-black">Address:
                    <span>, ${item.line_1}</span>
                    <span>, ${item.line_2}</span>
                    <span>, ${item.city.city_name}</span>
                    <span>, ${item.province.province_name}</span>
                    <span>, ${item.postal_code}</span>
                </p>
                <div class="mt-2">
                    <button class="delete-address-btn text-red-500 hover:text-red-600" onclick="deleteAddress(${item.id});">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            </div>
        `;

            const wrapper = document.createElement("div");
            wrapper.innerHTML = addressDesign;
            address_main.appendChild(wrapper.firstElementChild);
        });
    }
}

async function deleteAddress(addressId) {
    if (!addressId) return;

    const confirmDelete = await Swal.fire({
        title: "Are you sure?",
        text: "This will permanently delete the address.",
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Yes, delete it!",
        cancelButtonText: "Cancel"
    });

    if (!confirmDelete.isConfirmed) return;

    const response = await fetch(`AddressDelete?id=${addressId}`, {
        method: "DELETE"
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
       Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title: "Address Deleted",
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
                loadAddress();
            });
            loadAddress();
        } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'error',
                title: json.message || "Delete failed",
                showConfirmButton: false,
                timer: 3000,
                timerProgressBar: true
            });
        }
    }
}
