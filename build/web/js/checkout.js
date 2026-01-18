payhere.onCompleted = function onCompleted(orderId) {
    console.log("payhere.onCompleted fired, orderId:", orderId);

    Swal.fire({
        toast: true,
        position: 'top-end',
        icon: 'success',
        title: "Order Complete",
        showConfirmButton: false,
        timer: 3000,
        timerProgressBar: true,
        didOpen: (toast) => {
            toast.addEventListener('mouseenter', Swal.stopTimer);
            toast.addEventListener('mouseleave', Swal.resumeTimer);
        },
        didClose: () => {
            // Set flag in sessionStorage to trigger redirect after reload
            sessionStorage.setItem('redirectToCart', 'true');

            // Reload the current page
            window.location.reload();
        },
        customClass: {
            popup: 'rounded-lg text-sm shadow-md'
        }
    });
};

// On page load, check flag and redirect if set
window.addEventListener('load', () => {
    if (sessionStorage.getItem('redirectToCart') === 'true') {
        sessionStorage.removeItem('redirectToCart');
        window.location.href = 'cart.html';
    }
});

// Payment window closed
payhere.onDismissed = function onDismissed() {
    console.log("Payment dismissed");
};

// Error occurred
payhere.onError = function onError(error) {
    console.log("Error: " + error);
};

async function loadCheckOutData() {
    const response = await fetch("LoadCheckoutData");

    if (response.ok) {
        const json = await response.json();
        console.log(json.message);

        if (json.status) {
            console.log(json);

            const userAddressList = json.userAddress; // userAddress is an array or null
            const cityList = json.cityList;
            const provinceList = json.provinceList;
            const cartItems = json.cartList;
            const deliveryTypes = json.deliveryTypes;

            // Load cities
            let city_selecter = document.getElementById("city_selecter");
            city_selecter.innerHTML = '<option value="">Select City</option>';
            cityList.forEach(city => {
                let option = document.createElement("option");
                option.value = city.id;
                option.innerHTML = city.city_name;
                city_selecter.appendChild(option);
            });

            // Load provinces
            let province_selecter = document.getElementById("province_selecter");
            province_selecter.innerHTML = '<option value="">Select Province</option>';
            provinceList.forEach(province => {
                let option = document.createElement("option");
                option.value = province.id;
                option.innerHTML = province.province_name;
                province_selecter.appendChild(option);
            });

            if (!userAddressList || userAddressList.length === 0) {
                Swal.fire({
                    toast: true,
                    position: 'top-end',
                    icon: 'error',
                    title: "No Address Found! Please add an address before checkout.",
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
            } else {
                let address1 = document.getElementById("address");
                const checkbox = document.getElementById("checkbox");
                let first_name = document.getElementById("firstName");
                let last_name = document.getElementById("lastName");
                let line_one = document.getElementById("line1");
                let line_two = document.getElementById("line2");
                let postal_code = document.getElementById("zipCode");
                let mobile = document.getElementById("mobile");
                let city = document.getElementById("city_selecter");
                let province = document.getElementById("province_selecter");

                address1.innerHTML = '<option value="">Select Address</option>';
                userAddressList.forEach(address => {
                    let option = document.createElement("option");
                    option.value = address.id;
                    option.innerHTML = `${address.line_1}, ${address.line_2}, ${address.province.province_name}, ${address.city.city_name}, ${address.postal_code}`;
                    address1.appendChild(option);
                });

                // Function to fill form fields from selected address
                function fillFormFromSelectedAddress() {
                    const selectedId = parseInt(address1.value);
                    const selectedAddress = userAddressList.find(addr => addr.id === selectedId);
                    if (!selectedAddress) return;

                    first_name.value = selectedAddress.user?.first_name || "";
                    last_name.value = selectedAddress.user?.last_name || "";
                    line_one.value = selectedAddress.line_1 || "";
                    line_two.value = selectedAddress.line_2 || "";
                    postal_code.value = selectedAddress.postal_code || "";
                    mobile.value = selectedAddress.mobile || "";
                    city.value = selectedAddress.city?.id || "";
                    province.value = selectedAddress.province?.id || "";
                }

                // On address change
                address1.addEventListener("change", () => {
                    if (!checkbox.checked) {
                        fillFormFromSelectedAddress();
                    }
                });

                // On checkbox change
                checkbox.addEventListener("change", () => {
                    if (checkbox.checked) {
                        // Clear all fields
                        first_name.value = "";
                        last_name.value = "";
                        line_one.value = "";
                        line_two.value = "";
                        postal_code.value = "";
                        mobile.value = "";
                        city.value = "";
                        province.value = "";
                    } else {
                        fillFormFromSelectedAddress();
                    }
                });

                // Initialize form fields on page load if checkbox unchecked and address selected
                if (!checkbox.checked && address1.value) {
                    fillFormFromSelectedAddress();
                }
            }

            // Display cart items
            const main = document.getElementById("main");
            main.innerHTML = "";
            let total = 0;
            let item_count = 0;
            cartItems.forEach(cart => {
                item_count += cart.qty;
                let item_sub_total = Number(cart.qty) * Number(cart.product.price);
                let design = `
                    <div class="flex items-center border-b pb-4 animate-slide-in">
                        <img src="product-images/${cart.product.id}/image1.png" alt="" class="w-20 h-20 object-cover rounded-lg mr-4">
                        <div class="flex-1">
                            <h3 class="text-lg font-semibold text-gray-800">${cart.product.title}</h3>
                            <p class="text-gray-600">Quantity: ${cart.qty}</p>
                            <p class="text-gray-800 font-medium">Rs. ${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item_sub_total)}</p>
                        </div>
                    </div>
                `;
                total += item_sub_total;
                main.insertAdjacentHTML("beforeend", design);
            });

            // Update subtotal display (make sure this element exists)
            let st_subtotal_tr = document.getElementById("st_subtotal_tr");
            if (st_subtotal_tr) {
                st_subtotal_tr.querySelector("#st-product-total-amount").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(total);
            }

            let shipping_charges = 0;
            const city_select = document.getElementById("city_selecter");
            city_select.addEventListener("change", (e) => {
                let cityName = city_select.options[city_select.selectedIndex]?.innerHTML || "";
                if (cityName === "Colombo") {
                    shipping_charges = deliveryTypes[0].price;
                } else {
                    shipping_charges = deliveryTypes[1].price;
                }

                document.getElementById("shiping").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(shipping_charges);

                document.getElementById("total").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(shipping_charges + total);
            });

        }
    }
}

async function checkout() {
    let checkbox1 = document.getElementById("checkbox").checked;
    let first_name = document.getElementById("firstName");
    let last_name = document.getElementById("lastName");
    let city_select = document.getElementById("city_selecter");
    let province_select = document.getElementById("province_selecter");
    let line_one = document.getElementById("line1");
    let line_two = document.getElementById("line2");
    let postal_code = document.getElementById("zipCode");
    let mobile = document.getElementById("mobile");

    let data = {
        isCurrentAddress: checkbox1,
        firstName: first_name.value,
        lastName: last_name.value,
        citySelect: city_select.value,
        provinceSelect: province_select.value,
        lineOne: line_one.value,
        lineTwo: line_two.value,
        postalCode: postal_code.value,
        mobile: mobile.value
    };

    let dataJSON = JSON.stringify(data);

    const response = await fetch("CheckOut", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: dataJSON
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json);
            payhere.startPayment(json.payhereJson);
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
                    toast.addEventListener('mouseenter', Swal.stopTimer);
                    toast.addEventListener('mouseleave', Swal.resumeTimer);
                },
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md'
                }
            });
            console.log(json.message);
        }
    } else {
        console.log("Please try again!");
    }
}
