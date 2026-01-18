
function updateProductView(json) {
    const container = document.getElementById("main");
    container.innerHTML = "";

    json.productList.forEach(product => {
        const formattedPrice = new Intl.NumberFormat("en-US", {
            minimumFractionDigits: 2,
        }).format(product.price);

        const design = `
            <div class="swiper-slide bg-white rounded-xl shadow-md p-4 group relative transition-all duration-300 hover:shadow-xl hover:-translate-y-1">
                <a href="single-product-view.html?id=${product.id}">    
                    <div class="relative overflow-hidden">
                        <img src="product-images/${product.id}/image1.png" alt="Product" class="w-full h-48 object-contain rounded-lg transform transition-transform duration-300 group-hover:scale-105" />
                        ${product.qty === 0 ? '<span class="absolute top-16 left-1/2 transform -translate-x-1/2 bg-green-500 text-white text-xs px-2 py-1 rounded">OUT OF STOCK</span>' : ""}
                        <div class="absolute bottom-2 right-2 flex gap-2 transform translate-y-0 transition-all duration-300"></a>
                            <button onclick="addToCart(${product.id}, 1)" class="bg-white p-2 rounded-full shadow hover:text-orange-600 hover:scale-110 transition-transform">🛒</button>
                            <button class="bg-white p-2 rounded-full shadow hover:text-red-500 hover:scale-110 transition-transform">❤️</button>
                        </div>
                    </div>
                
                <div class="mt-4 space-y-1">
                    <p class="text-sm text-gray-500 transition group-hover:text-gray-700">${product.model.brand.name}</p>
                    <h3 class="text-md font-semibold text-gray-800 leading-tight transition group-hover:text-orange-600">
                        ${product.title}
                    </h3>
                    <p class="text-red-600 font-bold transition group-hover:scale-105">Rs. ${formattedPrice}</p>
                </div>
            </div>
        `;

        container.insertAdjacentHTML('beforeend', design);
    });
    console.log("1");
     let st_pagination_container = document.getElementById("st-pagination-container");
    st_pagination_container.innerHTML = "";
     console.log("2");
    let all_product_count = json.allProductCount;
    document.getElementById("results-total").innerHTML = all_product_count;
    let product_per_page = 4;
    let pages = Math.ceil(all_product_count / product_per_page); // round upper integer 
 console.log("3");
 //previous-button
    if (current_page !== 0) {
        let st_pagination_button_prev_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_prev_clone.innerHTML = "Prev";
        st_pagination_button_prev_clone.addEventListener(
            "click", (e) => {
                current_page--;
                searchProduct(current_page * product_per_page);
                e.preventDefault();
            });
        st_pagination_container.appendChild(st_pagination_button_prev_clone);
    }


    // pagination-buttons
    for (let i = 0; i < pages; i++) {
        let st_pagination_button_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_clone.innerHTML = i + 1;
        st_pagination_button_clone.addEventListener(
            "click", (e) => {
                current_page = i;
                searchProduct(i * product_per_page);
                e.preventDefault();
            });

        if (i === Number(current_page)) {
            st_pagination_button_clone.className = "axil-btn btn btn-primary btn-lg fw-bold ml--10";
        } else {
            st_pagination_button_clone.className = "axil-btn btn btn-outline-secondary btn-lg ml--10";
        }
        st_pagination_container.appendChild(st_pagination_button_clone);
    }

    // next-button
    if (current_page !== (pages - 1)) {
        let st_pagination_button_next_clone = st_pagination_button.cloneNode(true);
        st_pagination_button_next_clone.innerHTML = "Next";
        st_pagination_button_next_clone.addEventListener(
            "click", (e) => {
                current_page++;
                searchProduct(current_page * product_per_page);
                e.preventDefault();
            });
        st_pagination_container.appendChild(st_pagination_button_next_clone);
    }
}




