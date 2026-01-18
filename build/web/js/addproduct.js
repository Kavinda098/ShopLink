
var modelList;

window.addEventListener("load", async function () {

    loadData();

    const response = await fetch(
            "LoadProductData"
            );

    if (response.ok) {

        const responseJson = await response.json();

        if (responseJson.status) {
            // more optimized version for all loadings
            loadSelect("catergory", responseJson.catergoryList, "catergory");
            loadSelect("brand", responseJson.brandList, "name");
//            loadSelect("model",responseJson.modelList,"name");

            modelList = responseJson.modelList;

            loadSelect("storage", responseJson.storageList, "value");
            loadSelect("color", responseJson.colorList, "value");
            loadSelect("condition", responseJson.qualityList, "value");
            // more optimized version for all loadings




        } else {
            document.getElementById("message").innerHTML = "Unable to get product data. Please try again later 1";
        }

    } else {
        document.getElementById("message").innerHTML = "Unable to get product data. Please try again later 2";
    }

});





function loadSelect(selectId, list, property) {

    const select = document.getElementById(selectId);
    const selec2 = document.getElementById(modelBrand);
    list.forEach(item => {
        const option = document.createElement("option");
        option.innerHTML = item[property];
        option.value = item.id;
        select.appendChild(option);
    });


}

let swiperInstance = null;
async function loadData() {
    const response = await fetch("InsertProduct");
    if (response.ok) {
        const json = await response.json();
        const id = json.productListData.id
        const wrapper = document.getElementById("productDataWrapper");
        wrapper.innerHTML = ""; // Clear previous slides
        console.log(json.productListData);
        const timestamp = new Date().getTime();
        json.productListData.forEach(item => {
            const slide = document.createElement("div");
            slide.className = "swiper-slide";
            slide.innerHTML = `
        <div class="bg-white p-4 sm:p-6 rounded-lg shadow-md hover:shadow-lg transition-shadow duration-300 w-full max-w-xs mx-auto">
  <div class="w-full h-32 sm:h-40 bg-gray-200 rounded-md mb-3 flex items-center justify-center text-gray-500 text-base">
    <!-- Show image here -->
   <img
  src="product-images\\${item.id}\\image1.png"
  alt="${item.title}"
  class="h-full max-h-40 object-contain"
  onerror="this.onerror=null;this.src='https://via.placeholder.com/150?text=No+Image';"
/>

  </div>
  <h3 class="text-lg font-semibold text-gray-700">${item.title}</h3>
  <p class="text-gray-600 text-base">Brand: ${item.model.brand.name}</p>
  <p class="text-gray-600 text-base">Condition: ${item.quality.value} </p>
  <p class="text-gray-600 text-base">Color: ${item.color.value}</p>
  <button class="mt-3 text-orange-500 hover:underline text-base">Edit Product</button>
</div>
      `;
            wrapper.appendChild(slide);
        });

        // Initialize or Reinitialize Swiper
        if (swiperInstance)
            swiperInstance.destroy(true, true);
        swiperInstance = new Swiper('.myProductSwiper', {
            slidesPerView: 1,
            spaceBetween: 10,
            navigation: {
                nextEl: '.swiper-button-next',
                prevEl: '.swiper-button-prev',
            },
            breakpoints: {
                640: {slidesPerView: 2},
                768: {slidesPerView: 3},
                1024: {slidesPerView: 4},
            },
        });
    }
}


function loadModel() {

    const brandId = document.getElementById("brand").value;
    const modelSelect = document.getElementById("modelSelecter");
    modelSelecter.length = 1;

    modelList.forEach(item => {

        if (item.brand.id == brandId) {
            const option = document.createElement("option");
            option.innerHTML = item.name;
            option.value = item.id;
            modelSelect.appendChild(option);
        }

    });

}

async function SaveProduct() {
    const catergory = document.getElementById("catergory").value;

    const brand = document.getElementById("brand").value;
    const modelSelecter = document.getElementById("modelSelecter").value;
    const title = document.getElementById("title").value;
    const description = document.getElementById("description").value;
    const storage = document.getElementById("storage").value;
    const color = document.getElementById("color").value;
    const condition = document.getElementById("condition").value;
    const price = document.getElementById("price").value;
    const qty = document.getElementById("qty").value;



    const img1 = document.getElementById("img1").files[0];
    const img2 = document.getElementById("img2").files[0];
    const img3 = document.getElementById("img3").files[0];

    const form = new FormData();
    form.append("catergory", catergory);
    form.append("brand", brand);
    form.append("modelSelecter", modelSelecter);
    form.append("title", title);
    form.append("description", description);
    form.append("storage", storage);
    form.append("color", color);
    form.append("condition", condition);
    form.append("price", price);
    form.append("qty", qty);


    if (img1) {
        form.append("img1", img1);
    }
    if (img2)
        form.append("img2", img2);
    if (img3)
        form.append("img3", img3);





    const response = await fetch(
            "InsertProduct",
            {
                method: "POST",
                body: form

            }
    );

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
                customClass: {
                    popup: 'rounded-lg text-sm shadow-md'
                }
            }).then(() => {

                window.location.reload();
            });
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

    }
}

//load overview details
async function loadDataInBox() {
    const totalSales = document.getElementById("totalSales");
    const orders = document.getElementById("orders");
    const tottalCustomer = document.getElementById("tottalCustomer");

    const response = await fetch("OverView");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            totalSales.innerHTML = "Rs." + json.totalRevenue;
        }
    }
}
//load overview details