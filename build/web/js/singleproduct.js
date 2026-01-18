async function loadData() {
   
    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("id")) {
        const productId = searchParams.get("id");
        const response = await fetch("LoadSingleProduct?id=" + productId);

        if (response.ok) {

            const json = await response.json();
            console.log(json.product);
            const timestamp = new Date().getTime();

            document.getElementById("mainImage").src = "product-images\\" + json.product.id + "\\image1.png";
            document.getElementById("thumb1").src = "product-images\\" + json.product.id + "\\image1.png";
            document.getElementById("thumb1").dataset.img = "product-images\\" + json.product.id + "\\image1.png";
            document.getElementById("thumb2").src = "product-images\\" + json.product.id + "\\image2.png";
            document.getElementById("thumb2").dataset.img = "product-images\\" + json.product.id + "\\image2.png";

            document.getElementById("thumb3").src = "product-images\\" + json.product.id + "\\image3.png";
            document.getElementById("thumb3").dataset.img = "product-images\\" + json.product.id + "\\image3.png";
            document.getElementById("title").innerHTML = json.product.title;
            document.getElementById("brand").innerHTML = json.product.model.brand.name;
            document.getElementById("storage").innerHTML = json.product.storage.value;
            document.getElementById("price").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(json.product.price);
            document.getElementById("description").innerHTML = json.product.description;
            document.getElementById("color_name").innerHTML = json.product.color.value;
            document.getElementById("color_background").style.backgroundColor = json.product.color.value;


            const addToCartMain = document.getElementById("add-to-cart-man");
            addToCartMain.addEventListener("click", (e) => {
                addToCart(json.product.id, document.getElementById("quantity").textContent);
                e.preventDefault();
            });
            //stock Check
            let stockCheck = document.getElementById("stock");
            if (json.outstock_status) {
                stockCheck.innerHTML = "Out Stock"
                stockCheck.classList.remove("text-green-700");
                stockCheck.classList.add("text-red-700");
                stockCheck.classList.remove("bg-red-100");
                stockCheck.classList.add("bg-red-100");
                document.getElementById("payNow").disabled = true;
            }


            // Similar Product (Cloning Method)
            let similer_product_main = document.getElementById("similer_product_main");
            let similer_product_template = document.getElementById("similer_product"); // This should be a hidden template in HTML

            similer_product_main.innerHTML = "";
            similer_product_template.style.display = "none"; // Hide template

            console.log(json.productList);

            json.productList.forEach(item => {

                let productClone = similer_product_template.cloneNode(true);
                productClone.id = ""; // Clear duplicate ID
                productClone.style.display = "block"; // Make visible

                // Update link and image
                let link = document.createElement("a");
                link.href = "single-product-view.html?id=" + item.id;
                link.appendChild(productClone);

                // Update inner content
                productClone.querySelector("img").src = "http://localhost:8080/ShopLink/product-images/" + item.id + "/image1.png";

                productClone.querySelector("h3").innerText = item.title;

                let brandPara = productClone.querySelector("p:nth-of-type(1)");
                brandPara.innerHTML = `Brand: <span>${item.model.brand.name}</span>`;

                let storagePara = productClone.querySelector("p:nth-of-type(2)");
                storagePara.innerHTML = `Storage: <span>${item.storage.value}</span>`;

                let colorPara = productClone.querySelector("p:nth-of-type(3)");
                colorPara.innerHTML = `Color: <span>${item.color.value}</span>`;

                let pricePara = productClone.querySelector("p:nth-of-type(4)");
                pricePara.innerHTML = `Rs. <span>${new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.price)}</span>`;

                similer_product_main.appendChild(link);
            });

        }
    }
}

async function addToCart(productId, qty) {
    console.log(productId);
    console.log(qty);
    const response = await fetch("addToCart?prId=" + productId + "&qty=" + qty);
    
    if(response.ok){
        const json = await response.json();
        if(json.status){
         Swal.fire({
                toast: true,
                position: 'top-end',
                icon: 'success',
                title:"Add to cart Sucsessful",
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
                // This runs after the toast closes
                window.location.reload();
            });
        }else{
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
            }).then(() => {
                // This runs after the toast closes
                window.location.reload();
            });
        }
    }else{
        console.log(json.message)
    }
}

