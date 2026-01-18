async function loadData() {
    alert("ok");
    const response = await fetch("LoadAdvanceSearchData");
    if (response.ok) {
        const json = await response.json();

        if (json.status) {
            // Existing brand & condition setup
            loaddesigning("brand", json.brandList, "name");
            loaddesigning("condition", json.brandList, "value"); // 

            populateDropdown("color-dropdown", json.colorList, "value");
            populateDropdown("storage-dropdown", json.storageList, "value");

            setupDropdownSearch("color-search", "color-dropdown");
            setupDropdownSearch("storage-search", "storage-dropdown");

            console.log("Loaded color list:", json.colorList);
            console.log("Loaded storage list:", json.storageList);
        }
    }
}




async function searchProduct(firstResults) {
    const selectedBrandRadio = document.querySelector('input[name="brand"]:checked');
    let brandName = "";
    if (selectedBrandRadio) {
        brandName = selectedBrandRadio.closest("label").querySelector("span").textContent;
        console.log("Selected Brand:", brandName);
    }

   
//    const selectedColor = document.getElementById("color-dropdown").value;
//    const selectedStorage = document.getElementById("storage-dropdown").value;

    const selectedConditionRadio = document.querySelector('input[name="condition"]:checked');
    let conditionValue = "";
    if (selectedConditionRadio) {
        conditionValue = selectedConditionRadio.closest("label").querySelector("span").textContent;
    }

    const priceRangeInput = document.querySelector('input[type="range"]');
    const selectedPrice = priceRangeInput.value;
    console.log("Selected Price:", selectedPrice);

    const data = {
        firstResult: firstResults,
        brandName: brandName,
        conditionName: conditionValue,
        selectedPrice: selectedPrice
    };

    const dataJSON = JSON.stringify(data);

    const response = await fetch("AdvanceSearch", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: dataJSON
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json.productList);
            updateProductView(json);
        }
    }
}

const st_product = document.getElementById("main"); // product card parent node
let st_pagination_button = document.getElementById("st-pagination-button");
let current_page = 0;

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
                        <img src="product-images/${product.id}/image1.png" alt="Product" class="w-full h-48 object-contain rounded-lg transform transition-transform duration-300 group-hover:scale-105" /></a>
                        ${product.qty === 0 ? '<span class="absolute top-16 left-1/2 transform -translate-x-1/2 bg-red-500 text-white text-xs px-2 py-1 rounded">OUT OF STOCK</span>' : ""}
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

    // Attach event listener to add-to-cart buttons
    document.querySelectorAll(".add-to-cart").forEach(btn => {
        btn.addEventListener("click", (e) => {
            e.preventDefault();
            const id = btn.getAttribute("data-id");
            addToCart(id, 1);
        });
    });

    let st_pagination_container = document.getElementById("st-pagination-container");
    st_pagination_container.innerHTML = "";

    let all_product_count = json.allProductCount;
    document.getElementById("results-total").innerHTML = all_product_count;
    let product_per_page = 4;
    let pages = Math.ceil(all_product_count / product_per_page);

    // Prev button
    if (current_page !== 0) {
        let prevClone = st_pagination_button.cloneNode(true);
        prevClone.innerHTML = "Prev";
        prevClone.addEventListener("click", (e) => {
            current_page--;
            searchProduct(current_page * product_per_page);
            e.preventDefault();
        });
        st_pagination_container.appendChild(prevClone);
    }

    // Number buttons
    for (let i = 0; i < pages; i++) {
        let pageClone = st_pagination_button.cloneNode(true);
        pageClone.innerHTML = i + 1;
        pageClone.addEventListener("click", (e) => {
            current_page = i;
            searchProduct(i * product_per_page);
            e.preventDefault();
        });
        if (i === Number(current_page)) {
            pageClone.className = "axil-btn btn btn-primary btn-lg fw-bold ml--10";
        } else {
            pageClone.className = "axil-btn btn btn-outline-secondary btn-lg ml--10";
        }
        st_pagination_container.appendChild(pageClone);
    }

    // Next button
    if (current_page !== (pages - 1)) {
        let nextClone = st_pagination_button.cloneNode(true);
        nextClone.innerHTML = "Next";
        nextClone.addEventListener("click", (e) => {
            current_page++;
            searchProduct(current_page * product_per_page);
            e.preventDefault();
        });
        st_pagination_container.appendChild(nextClone);
    }
}

// Add to Cart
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
