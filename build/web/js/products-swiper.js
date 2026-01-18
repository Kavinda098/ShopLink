document.addEventListener("DOMContentLoaded", function () {
    // Mobile Phones Swiper
    new Swiper('.mySwiper-mobile-phones', {
        slidesPerView: 1.25,
        spaceBetween: 18,
        navigation: {
            nextEl: `.mySwiper-mobile-phones .swiper-button-next`,
            prevEl: `.mySwiper-mobile-phones .swiper-button-prev`,
        },
        breakpoints: {
            480: { slidesPerView: 1.5 },
            640: { slidesPerView: 2.2 },
            768: { slidesPerView: 2.5 },
            1024: { slidesPerView: 3.5 },
            1280: { slidesPerView: 4.2 }
        }
    });
    // Laptops Swiper
    new Swiper('.mySwiper-laptops', {
        slidesPerView: 1.25,
        spaceBetween: 18,
        navigation: {
            nextEl: `.mySwiper-laptops .swiper-button-next`,
            prevEl: `.mySwiper-laptops .swiper-button-prev`,
        },
        breakpoints: {
            480: { slidesPerView: 1.5 },
            640: { slidesPerView: 2.2 },
            768: { slidesPerView: 2.5 },
            1024: { slidesPerView: 3.5 },
            1280: { slidesPerView: 4.2 }
        }
    });
    // Add similar Swiper initializations for other categories (Speakers, Handfree, Drones, etc.)
});