async function loadData() {
    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("cat_id")) {
        const catergory_id = searchParams.get("cat_id");
        console.log(catergory_id);

        const response = await fetch("LoadAdvanceSearchProduct?cat_id=" + catergory_id);

        if (response.ok) {
            const json = await response.json();
            const main = document.getElementById("main");
            main.innerHTML = "";

            json.productList.forEach(product => {
                let design = `
                    <div class="swiper-slide bg-white rounded-xl shadow-md p-4 group relative transition-all duration-300 hover:shadow-xl hover:-translate-y-1">
                        <a href="single-product-view.html?id=${product.id}">    
                            <div class="relative overflow-hidden">
                                <img src="product-images/${product.id}/image1.png" alt="Product" class="w-full h-48 object-contain rounded-lg transform transition-transform duration-300 group-hover:scale-105" />
                                ${product.qty === 0 ? '<span class="absolute top-16 left-1/2 transform -translate-x-1/2 bg-red-500 text-white text-xs px-2 py-1 rounded">OUT OF STOCK</span>' : ""}
                              
                            </div>
                            <div class="mt-4 space-y-1">
                                <p class="text-sm text-gray-500 transition group-hover:text-gray-700">${product.model.brand.name}</p>
                                <h3 class="text-md font-semibold text-gray-800 leading-tight transition group-hover:text-orange-600">
                                    ${product.title}
                                </h3>
                                <p class="text-red-600 font-bold transition group-hover:scale-105">Rs. ${product.price}</p>
                            </div>
                        </a>
                    </div>
                `;

                const wrapper = document.createElement("div");
                wrapper.innerHTML = design;
                main.appendChild(wrapper.firstElementChild);
            });

            /** PAGINATION PART **/
            let st_pagination_container = document.getElementById("st-pagination-container");
            st_pagination_container.innerHTML = "";

            let all_product_count = json.allProductCount;
            document.getElementById("results-total").innerHTML = all_product_count;

            let product_per_page = 4;
            let pages = Math.ceil(all_product_count / product_per_page);

            // Prev button
            if (current_page !== 0) {
                let st_pagination_button_prev_clone = st_pagination_button.cloneNode(true);
                st_pagination_button_prev_clone.innerHTML = "Prev";
                st_pagination_button_prev_clone.addEventListener("click", (e) => {
                    current_page--;
                    searchProduct(current_page * product_per_page);
                    e.preventDefault();
                });
                st_pagination_container.appendChild(st_pagination_button_prev_clone);
            }

            // Number buttons
            for (let i = 0; i < pages; i++) {
                let st_pagination_button_clone = st_pagination_button.cloneNode(true);
                st_pagination_button_clone.innerHTML = i + 1;
                st_pagination_button_clone.addEventListener("click", (e) => {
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

            // Next button
            if (current_page !== (pages - 1)) {
                let st_pagination_button_next_clone = st_pagination_button.cloneNode(true);
                st_pagination_button_next_clone.innerHTML = "Next";
                st_pagination_button_next_clone.addEventListener("click", (e) => {
                    current_page++;
                    searchProduct(current_page * product_per_page);
                    e.preventDefault();
                });
                st_pagination_container.appendChild(st_pagination_button_next_clone);
            }
        }
    }

    const response = await fetch("LoadAdvanceSearchData");
    if (response.ok) {
        const json = await response.json();
        console.log(json.brandList);
        if (json.status) {
            loaddesigning("brand", json.brandList, "name");
            loaddesigning("condition", json.qualityList, "value");
            loaddesigning("color", json.colorList, "value");
            loaddesigning("storage", json.storageList, "value");
        }
    }
}

function loaddesigning(prefix, dataList, property) {
    const main_view = document.getElementById(prefix + "-section");
    if (main_view) {
        main_view.innerHTML = "";
    } else {
        console.warn(`Element with id "${prefix}-section" not found`);
    }



    if (prefix === "brand") {
        dataList.forEach(item => {
            let design = `
                <label class="filter-option flex items-center p-2 rounded-md hover:bg-orange-600 hover:text-white transition">
                    <input type="radio" name="brand" value="${item.name}" class="mr-2 accent-orange-500">
                    <span>${item.name}</span>
                </label>
            `;
            let container = document.createElement("div");
            container.className = "space-y-2 text-gray-700 pt-3";
            container.innerHTML = design;
            main_view.appendChild(container);
        });
    }

    if (prefix === "condition") {
        dataList.forEach(item => {
            let design = `
                <label class="filter-option flex items-center p-2 rounded-md hover:bg-orange-600 hover:text-white transition">
                    <input type="radio" name="condition" class="mr-2 accent-orange-500">
                    <span>${item.value}</span>
                </label>
            `;
            let container = document.createElement("div");
            container.innerHTML = design;
            main_view.appendChild(container);
        });
    }


    const all_li = document.querySelectorAll("#" + prefix + "-options li");
    all_li.forEach(list => {
        list.addEventListener("click", function () {
            all_li.forEach(y => y.classList.remove("chosen"));
            this.classList.add("chosen");
        });
    });
}
