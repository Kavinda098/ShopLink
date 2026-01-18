async function loadCartProduct() {
    try {
        const response = await fetch("CartProductLoad");

        if (!response.ok) {
            console.error("CartProductLoad request failed:", response.status);
            return;
        }

        const json = await response.json();

        if (!json.status) {
            console.log("Cart is empty or failed to load.");
            return;
        }

        const cart_container = document.getElementById("product_cart_container");
        cart_container.innerHTML = "";

        let total = 0;
        let totalQty = 0;

        json.cartItems.forEach(cart => {
            if (!cart || !cart.product || !cart.product.id) {
                console.warn("Invalid cart item:", cart);
                return;
            }

            const cartId = cart.id;  
            const productId = cart.product.id;
            const productTitle = cart.product.title;
            const brandName = cart.product.model.brand.name;
            const productPrice = cart.product.price;
            const qty = cart.qty;

            const productSubTotal = productPrice * qty;
            total += productSubTotal;
            totalQty += qty;

            const cartData = `
                <div class="flex items-center justify-between p-6 bg-gray-50 rounded-xl shadow-sm hover:shadow-md transition-shadow duration-300">
                    <div class="flex items-center space-x-4">
                        <img src="product-images/${productId}/image1.png" alt="Product" class="w-20 h-20 rounded-lg object-cover">
                        <div>
                            <h3 class="text-lg font-semibold text-gray-800">${productTitle}</h3>
                            <p class="text-sm text-gray-500">${brandName}</p>
                        </div>
                    </div>
                    <div class="flex items-center space-x-8">
                        <div class="flex items-center space-x-2">
                            Quantity: <h3>${qty}</h3>
                        </div>
                        <p class="text-lg font-semibold text-gray-800">
                            Rs. <span>${new Intl.NumberFormat("en-US", { minimumFractionDigits: 2 }).format(productPrice)}</span>
                        </p>
                        <button class="text-gray-400 hover:text-red-500 transition-colors duration-200" onclick="deleteItem(${cartId})">
                            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                            </svg>
                        </button>
                    </div>
                </div>
            `;

            cart_container.innerHTML += cartData;
        });

        document.getElementById("all_qty").innerText = totalQty;
        document.getElementById("Total_Price").innerText = "Rs. " + new Intl.NumberFormat("en-US", {
            minimumFractionDigits: 2
        }).format(total);

    } catch (error) {
        console.error("Error in loadCartProduct:", error);
    }
}

async function deleteItem(cartId) {
    console.log("Deleting cart id:", cartId);
    Swal.fire({
        title: 'Are you sure?',
        text: 'This item will be removed from your cart.',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: 'Yes, remove it',
        cancelButtonText: 'Cancel'
    }).then(async (result) => {
        if (result.isConfirmed) {
            try {
                const cartdata = { cartId };  // create JSON object with cartId
                const cartIdJson = JSON.stringify(cartdata);  // stringify the object
                
                const response = await fetch("CartDelete", {
                    method: "POST",
                    body: cartIdJson,
                    headers: {  // correct header key "headers"
                        "Content-Type": "application/json"
                    }
                });

                if (response.ok) {
                    const json = await response.json();
                    if (json.success) {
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
                  loadCartProduct(); 
            });
                      // refresh cart after deletion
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
                } else {
            Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'error',
                title: "faild to delete cart item",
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
            } catch (error) {
                console.error("Network or other error:", error);
                Swal.fire({
                    icon: 'error',
                    title: 'Network error',
                    text: 'Could not connect to the server.'
                });
            }
        }
    });
}

window.onload = function () {
    console.log("Loading cart...");
    loadCartProduct();
};
