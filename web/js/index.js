async function indexOnload() {
    await CheckSessionCart();
//    await sidePanelCartLoad();
//    await cartItemCount();
    await indexData();
    if (!checkSessionExpiry()) return;

}

async function CheckSessionCart() {
   
    const response = await fetch("CheckSessionCart");
    if (!response.ok) {
        console.log("Something went wrong! Try again shortly");
    }
}

//async function cartItemCount() {
//    console.log("okkkkk");
//    const response = await fetch("CartProductLoad");
//
//    if (response.ok) {
//        const json = await response.json();
//        console.log("awaaa");
//
//        const cartCount = json.cart_count ?? 0;
//        document.getElementById("cart-count").innerHTML = cartCount;
//        console.log(cartCount);
//    } else {
//        console.log("Failed to load cart count.");
//    }
//}
//
//async function sidePanelCartLoad() {
//    const response = await fetch("CartProductLoad");
//    if (response.ok) {
//        const json = await response.json();
//
//        if (json.status) {
//            const container = document.getElementById("container");
//            container.innerHTML = "";
//
//            let total = 0;
//
//           json.cartItems.forEach(cart => {
//    let productSubTotal = cart.product.price * cart.qty;
//    total += productSubTotal;
//
//    let cartData = `
//    <div class="flex items-center space-x-4 p-3 bg-gray-50 rounded-lg">
//        <img src="product-images/${cart.product.id}/image1.png" alt="Product" class="w-16 h-16 object-cover rounded">
//        <div class="flex-1">
//            <h3 class="text-sm font-medium text-gray-800">${cart.product.title}</h3>
//            <p class="text-sm text-gray-500">Rs.<span>${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(cart.product.price)}</span></p>
//            <div class="flex items-center space-x-2 mt-1">
//                <h3 class="text-sm text-gray-800">Quantity: <span>${cart.qty}</span></h3>
//            </div>
//        </div>
//        <button onclick="" class="text-red-500 hover:text-red-600 remove-btn">
//            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24" stroke-width="2">
//                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
//            </svg>
//        </button>
//    </div>`;
//
//    container.innerHTML += cartData;
//});
//
//
//            document.getElementById("cartTotal").innerHTML = total;
//        }
//    }
//}


async function indexData() {
    const response = await fetch("LoadIndexData");

    if (response.ok) {
        const json = await response.json();
        const main = document.getElementById("main");
        main.innerHTML = "";

        for (const [categoryName, productList] of Object.entries(json.productsByCategory)) {
            let swiperSlides = "";
            let cat_id;

            productList.forEach(product => {
                cat_id = product.catergory.id;

                swiperSlides += `
                  <div class="swiper-slide bg-white rounded-xl shadow-md p-4 group relative transition-all duration-300 hover:shadow-xl hover:-translate-y-1">
                    <a href="single-product-view.html?id=${product.id}">
                        <div class="relative overflow-hidden">
                            <img src="product-images/${product.id}/image1.png" alt="Product" class="w-full h-48 object-contain rounded-lg transform transition-transform duration-300 group-hover:scale-105" />
                            ${product.qty === 0 ? '<span class="absolute top-16 left-1/2 transform -translate-x-1/2 bg-red-500 text-white text-xs px-2 py-1 rounded">OUT OF STOCK</span>' : ""}
                            <div class="absolute bottom-2 right-2 flex gap-2 transform translate-y-0 transition-all duration-300">
                                <button class="bg-white p-2 rounded-full shadow hover:text-orange-600 hover:scale-110 transition-transform add-to-cart" data-id="${product.id}">🛒</button>
                            </div>
                        </div>
                        <div class="mt-4 space-y-1">
                            <p class="text-sm text-gray-500 transition group-hover:text-gray-700">${product.model.brand.name}</p>
                            <h3 class="text-md font-semibold text-gray-800 leading-tight transition group-hover:text-orange-600">
                                ${product.title}
                            </h3>
                            <p class="text-red-600 font-bold transition group-hover:scale-105">Rs. ${product.price}</p>
                        </div>
                    </a>
                  </div>`;
            });

            const design = `
            <section class="max-w-7xl mx-auto px-4 py-10">
                <div class="flex justify-between items-center mb-4">
                    <h2 class="text-2xl md:text-3xl font-black tracking-wide">
                        <span class="bg-orange-400 px-2 text-black">${categoryName}</span>
                    </h2>
                    <a href="advancesearch.html?cat_id=${cat_id}" class="text-orange-600 font-semibold hover:underline hover:scale-105 transition-transform duration-300">See All</a>
                </div>
                <div class="swiper mySwiper">
                    <div class="swiper-wrapper">
                        ${swiperSlides}
                    </div>
                </div>
            </section>`;

            main.innerHTML += design;
        }

        new Swiper(".mySwiper", {
            slidesPerView: 1,
            spaceBetween: 10,
            breakpoints: {
                640: {slidesPerView: 2},
                768: {slidesPerView: 3},
                1024: {slidesPerView: 4}
            }
        });

        // Now attach event listener to all add-to-cart buttons
        document.querySelectorAll(".add-to-cart").forEach(btn => {
            btn.addEventListener("click", (e) => {
                e.preventDefault();
                const id = btn.getAttribute("data-id");
                addToCart(id, 1);
            });
        });
    }
}

async function addToCart(productId, qty) {
    console.log(productId, qty);
    const response = await fetch("addToCart?prId=" + productId + "&qty=" + qty);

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
                customClass: {popup: 'rounded-lg text-sm shadow-md'}
            }).then(() => window.location.reload());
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
                customClass: {popup: 'rounded-lg text-sm shadow-md'}
            }).then(() => window.location.reload());
        }
    } else {
        console.log("Failed to add to cart");
    }
}
function checkSessionExpiry() {
    const sessionTimestamp = sessionStorage.getItem("session_timestamp");

    if (!sessionTimestamp || Date.now() - Number(sessionTimestamp) > 1 * 60 * 1000) {
        sessionStorage.clear();
     
        return false;
    }

    return true;
}



