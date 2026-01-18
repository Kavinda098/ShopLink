// Sidebar functionality
const sidebar = document.getElementById('sidebar');
const openSidebarBtn = document.getElementById('openSidebar');
const closeSidebarBtn = document.getElementById('closeSidebar');
const sidebarLinks = document.querySelectorAll('.sidebar-link');
const sections = document.querySelectorAll('.section-block');

function showSection(section) {
  sections.forEach(sec => {
    if (sec.getAttribute('data-section') === section) {
      sec.classList.remove('hidden');
    } else {
      sec.classList.add('hidden');
    }
  });
  sidebarLinks.forEach(link => {
    if (link.getAttribute('data-section') === section) {
      link.classList.add('bg-orange-500', 'scale-105');
    } else {
      link.classList.remove('bg-orange-500', 'scale-105');
    }
  });
}

sidebarLinks.forEach(link => {
  link.addEventListener('click', function() {
    const section = this.getAttribute('data-section');
    showSection(section);
    // Close sidebar on mobile
    if (window.innerWidth < 768) {
      sidebar.classList.add('-translate-x-full');
    }
  });
});

openSidebarBtn.addEventListener('click', function() {
  sidebar.classList.remove('-translate-x-full');
});

closeSidebarBtn.addEventListener('click', function() {
  sidebar.classList.add('-translate-x-full');
});

window.addEventListener('resize', function() {
  if (window.innerWidth >= 768) {
    sidebar.classList.remove('-translate-x-full');
  } else {
    sidebar.classList.add('-translate-x-full');
  }
});

// On page load, show Overview section
showSection('Overview');

// Add Product Expand/Collapse functionality (in Products section)
const toggleAddProductBtn = document.getElementById('toggleAddProduct');
const addProductSection = document.getElementById('addProductSection');
const collapseAddProductBtn = document.getElementById('collapseAddProduct');
const addProductBtnIcon = document.getElementById('addProductBtnIcon');
const toggleAddProductText = document.getElementById('toggleAddProductText');

if (toggleAddProductBtn && addProductSection && addProductBtnIcon && toggleAddProductText && collapseAddProductBtn) {
  toggleAddProductBtn.addEventListener('click', () => {
    const expanded = !addProductSection.classList.contains('hidden');
    if (expanded) {
      addProductSection.classList.add('hidden');
      addProductBtnIcon.innerText = '＋';
      toggleAddProductText.innerText = 'Expand Add Product';
    } else {
      addProductSection.classList.remove('hidden');
      addProductBtnIcon.innerText = '－';
      toggleAddProductText.innerText = 'Collapse Add Product';
      toggleAddProductBtn.scrollIntoView({ behavior: "smooth", block: "center" });
    }
  });

  collapseAddProductBtn.addEventListener('click', () => {
    addProductSection.classList.add('hidden');
    addProductBtnIcon.innerText = '＋';
    toggleAddProductText.innerText = 'Expand Add Product';
  });
}

// Swiper JS for products (initialize only when Products section exists)
document.addEventListener("DOMContentLoaded", function() {
  if (document.querySelector('.myProductSwiper')) {
    new Swiper('.myProductSwiper', {
      slidesPerView: 1.25,
      spaceBetween: 18,
      navigation: {
        nextEl: '.myProductSwiper .swiper-button-next',
        prevEl: '.myProductSwiper .swiper-button-prev',
      },
      breakpoints: {
        480: { slidesPerView: 1.5 },
        640: { slidesPerView: 2.2 },
        768: { slidesPerView: 2.5 },
        1024: { slidesPerView: 3.5 },
        1280: { slidesPerView: 4.2 }
      }
    });
  }
});


function openModal(productId) {
    document.getElementById('productModal').classList.remove('hidden');
}
function closeModal() {
    document.getElementById('productModal').classList.add('hidden');
}