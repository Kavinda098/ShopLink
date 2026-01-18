window.addEventListener("load", async function () {
console.log("side cart load");
    const response = await fetch("CartProductLoad");
    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            const container = document.getElementById("container");
            container.innerHTML = "";

            let total = 0;

           json.cartItems.forEach(cart => {
    let productSubTotal = cart.product.price * cart.qty;
    total += productSubTotal;

    let cartData = `
    <div class="flex items-center space-x-4 p-3 bg-gray-50 rounded-lg">
        <img src="product-images/${cart.product.id}/image1.png" alt="Product" class="w-16 h-16 object-cover rounded">
        <div class="flex-1">
            <h3 class="text-sm font-medium text-gray-800">${cart.product.title}</h3>
            <p class="text-sm text-gray-500">Rs.<span>${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(cart.product.price)}</span></p>
            <div class="flex items-center space-x-2 mt-1">
                <h3 class="text-sm text-gray-800">Quantity: <span>${cart.qty}</span></h3>
            </div>
        </div>
        <button onclick="" class="text-red-500 hover:text-red-600 remove-btn">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
            </svg>
        </button>
    </div>`;

    container.innerHTML += cartData;
});


            document.getElementById("cartTotal").innerHTML = total;
        }
    }

});
window.addEventListener("load", async function () {

    
    console.log("cart count load");
    const response = await fetch("CartProductLoad");

    if (response.ok) {
        const json = await response.json();
        console.log("awaaa");

        const cartCount = json.cart_count ?? 0;
        document.getElementById("cart-count").innerHTML = cartCount;
        console.log(cartCount);
    } else {
        console.log("Failed to load cart count.");
    }

});
