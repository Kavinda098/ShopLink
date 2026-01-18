let allProducts = [];

window.addEventListener("load", async function () {
    try {
        // Load products
        const response = await fetch("Store");
        if (response.ok) {
            const json = await response.json();
            allProducts = json.productList;

            const main = document.getElementById("main_store_Product_card");
            main.innerHTML = "";

            json.productList.forEach(item => {
                const stockLabel = item.qty > 0
                    ? `<span class="inline-block mt-2 px-3 py-1 text-xs font-medium text-white bg-green-500 rounded-full">In Stock</span>`
                    : `<span class="inline-block mt-2 px-3 py-1 text-xs font-medium text-white bg-red-500 rounded-full">Out of Stock</span>`;

                const card = document.createElement("div");
                card.className = "bg-white rounded-lg shadow-md overflow-hidden flex flex-col w-full";

                card.innerHTML = `
                    <img src="product-images/${item.id}/image1.png"
                         alt="Product Image"
                         class="w-full h-48 object-cover">

                    <div class="p-4 flex flex-col flex-grow">
                        <h3 class="text-lg font-semibold text-gray-800 mb-1">${item.title}</h3>
                        <p class="text-sm text-gray-600">Brand: ${item.model.brand.name}</p>
                        <p class="text-sm text-gray-600">Storage: ${item.storage.value}</p>
                        <p class="text-sm text-gray-600">Color: ${item.color.value}</p>
                        <p class="text-sm text-gray-600">Condition: ${item.quality.value}</p>
                        
                        <div class="mt-auto">
                            ${stockLabel}
                            <button class="mt-4 w-full bg-orange-500 text-white px-4 py-2 rounded-lg hover:bg-orange-600 transition-colors duration-300 text-base"
                                    onclick="openModal('${item.id}')">
                                Update Product
                            </button>
                        </div>
                    </div>
                `;
                main.appendChild(card);
            });
        } else {
            console.error("Failed to fetch products. Status:", response.status);
        }

        // Load colors & storages
        const response2 = await fetch("LoadProductData");
        if (response2.ok) {
            const json2 = await response2.json();

            const select1 = document.getElementById("model_color");
            select1.innerHTML = "<option value='0'>Select color</option>";
            json2.colorList.forEach(item => {
                const option = document.createElement("option");
                option.textContent = item.value;
                option.value = item.id;
                select1.appendChild(option);
            });

            const select2 = document.getElementById("model_storage");
            select2.innerHTML = "<option value='0'>Select Storage</option>";
            json2.storageList.forEach(item => {
                const option = document.createElement("option");
                option.textContent = item.value;
                option.value = item.id;
                select2.appendChild(option);
            });
        } else {
            console.error("Failed to fetch colors/storage. Status:", response2.status);
        }
    } catch (err) {
        console.error("Error loading data:", err);
    }
});

function openModal(productId) {
    const modal = document.getElementById("productModal");
    const product = allProducts.find(p => p.id == productId);
    if (!product) return;

    modal.dataset.productId = productId;

    document.getElementById("modal_product_title").value = product.title;
    document.getElementById("modal_product_brand").value = product.model.brand.name;
    document.getElementById("model_color").value = product.color.id;
    document.getElementById("model_storage").value = product.storage.id;
    document.getElementById("modal_product_qty").value = product.qty;
    document.getElementById("modal_product_price").value = product.price;

    modal.classList.remove("hidden");
}

function closeModal() {
    const modal = document.getElementById("productModal");
    modal.classList.add("hidden");
    modal.dataset.productId = "";
}

async function updateProduct() {
    const modal = document.getElementById("productModal");
    const productId = modal.dataset.productId;
    if (!productId) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'No product selected!' });
        return;
    }

    const colorId = document.getElementById("model_color").value;
    const storageId = document.getElementById("model_storage").value;
    const qty = document.getElementById("modal_product_qty").value.trim();
    const price = document.getElementById("modal_product_price").value.trim();


    const data = {
        id: productId,
        colorId: colorId,
        storageId: storageId,
        qty: qty,
        price: price
    };

    try {
        const response = await fetch("UpdateProduct", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data)
        });

        if (response.ok) {
            const resJson = await response.json();
            if (resJson.status === "success") {
                Swal.fire({ icon: 'success', title: 'Success', text: resJson.message || 'Product updated successfully.' });
                closeModal();
                window.location.reload();
            } else {
                Swal.fire({ icon: 'error', title: 'Error', text: resJson.message || 'Update failed.' });
            }
        } else {
            Swal.fire({ icon: 'error', title: 'Error', text: `Server error: ${response.status}` });
        }
    } catch (err) {
        Swal.fire({ icon: 'error', title: 'Error', text: 'Failed to update product.' });
        console.error("Update error:", err);
    }
}
