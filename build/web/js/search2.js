async function search() {
    const searchInput = document.getElementById("modalSearchInput");
    const search_main = document.getElementById("search-main");
    const searchValue = searchInput.value.trim();

    if (searchValue === "") {
        search_main.innerHTML = ""; // Clear previous results if input is empty
        return;
    }

    const data = { searchValue };
    const jsonData = JSON.stringify(data);

    try {
        const response = await fetch("Search", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: jsonData
        });

        if (response.ok) {
            const json = await response.json();

            if (json.status && json.productList.length > 0) {
                search_main.innerHTML = ""; // Clear old results

                json.productList.forEach(item => {
                    const design = `
                       <a href="single-product-view.html?id=${item.id}"> <div class="relative w-24 h-24 flex-shrink-0">
                            <img src="product-images/${item.id}/image1.png" alt="Sample Product"
                                class="w-full h-full object-contain rounded-lg" />
                        </div>
                        <div class="ml-4 flex-grow">
                            <p class="text-sm text-gray-500">${item.model?.brand?.name || "Unknown Brand"}</p>
                            <h3 class="text-md font-semibold text-gray-800 leading-tight">${item.title}</h3>
                            <p class="text-red-600 font-bold">Rs. ${item.price}</p>
                        </div></a>
                    `;

                    const wrapper = document.createElement("div");
                    wrapper.classList.add(
                        "flex", "items-center", "p-4", "border-b", "border-gray-200",
                        "cursor-pointer", "space-x-4", "hover:bg-gray-100", "transition"
                    );

                    wrapper.innerHTML = design;
                    search_main.appendChild(wrapper);
                });

                Object.assign(search_main.style, {
                    display: "flex",
                    flexDirection: "column",
                    overflowY: "auto",
                    maxHeight: "400px",
                });

                search_main.classList.remove("flex-col");

            } else {
                search_main.innerHTML = `<p class="p-4 text-gray-500 text-center">No products found.</p>`;
            }
        } else {
            console.error("Search request failed");
            search_main.innerHTML = `<p class="p-4 text-red-500 text-center">Error loading results.</p>`;
        }
    } catch (error) {
        console.error("Search error:", error);
        search_main.innerHTML = `<p class="p-4 text-red-500 text-center">Something went wrong.</p>`;
    }
}
