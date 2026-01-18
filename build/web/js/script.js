document.addEventListener('DOMContentLoaded', () => {
    // Sign In Overlay Controls
    const signinBtn = document.getElementById('signin');
    const overlay = document.getElementById('signInOverlay');
    const closeBtn = document.getElementById('closeBtn');

    if (signinBtn && overlay) {
        signinBtn.addEventListener('click', () => {
            overlay.classList.remove('hidden');
        });
    }

    if (closeBtn && overlay) {
        closeBtn.addEventListener('click', () => {
            overlay.classList.add('hidden');
        });
    }

    // Sign Up Overlay Controls
    const signUpBtn = document.getElementById('signUp');
    const signUpOverlay = document.getElementById('signUpOverlay');
    const signUpClose = document.getElementById('signUpCloseBtn'); // corrected ID

    if (signUpBtn && signUpOverlay) {
        signUpBtn.addEventListener('click', () => {
            signUpOverlay.classList.remove('hidden');
        });
    }

    if (signUpClose && signUpOverlay) {
        signUpClose.addEventListener('click', () => {
            signUpOverlay.classList.add('hidden');
        });
    }

    // Dropdown for mobile category
    const dropdown = document.getElementById('category-dropdown-mobile');
    const dropdownToggle = document.getElementById('dropdownToggle'); // assume trigger button

    if (dropdownToggle && dropdown) {
        dropdownToggle.addEventListener('click', () => {
            dropdown.classList.toggle('hidden');
        });
    }
});

//................................................Index Product........................................................
const swiper = new Swiper('.swiper', {
  // Optional parameters
  direction: 'vertical',
  loop: true,

  // If we need pagination
  pagination: {
    el: '.swiper-pagination',
  },

  // Navigation arrows
  navigation: {
    nextEl: '.swiper-button-next',
    prevEl: '.swiper-button-prev',
  },

  // And if we need scrollbar
  scrollbar: {
    el: '.swiper-scrollbar',
  },
});
//.................................................Index product.......................................................



//.................................................Seller Dashboard.......................................................
// Sidebar open/close for mobile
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
    sidebar.classList.add('-translate-x-full');
  });
});
//
//openSidebarBtn.addEventListener('click', function() {
//  sidebar.classList.remove('-translate-x-full');
//});

closeSidebarBtn.addEventListener('click', function() {
  sidebar.classList.add('-translate-x-full');
});

// For desktop, always show sidebar
window.addEventListener('resize', function() {
  if (window.innerWidth >= 768) {
    sidebar.classList.remove('-translate-x-full');
  } else {
    sidebar.classList.add('-translate-x-full');
  }
});

// On page load, show Overview section
showSection('Overview');
//.................................................Seller Dashboard.......................................................