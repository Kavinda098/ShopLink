async function loadUserProfile() {
  try {
    const response = await fetch('GetUserProfile');
    if (!response.ok) throw new Error('Failed to load user profile');

    const user = await response.json();

    document.getElementById('firstName').value = user.firstName || '';
    document.getElementById('lastName').value = user.lastName || '';
  } catch (error) {
    console.error('Error loading user profile:', error);
  }
}

async function submitUpdateProfile() {
 

  const firstName = document.getElementById('firstName').value.trim();
  const lastName = document.getElementById('lastName').value.trim();
  const currentPassword = document.getElementById('currentPassword').value;
  const newPassword = document.getElementById('newPassword').value;
  const confirmPassword = document.getElementById('confirmPassword').value;

  if (!firstName || !lastName || !currentPassword) {
    Swal.fire({
      icon: 'warning',
      title: 'Please fill all required fields including current password.'
    });
    return;
  }

  const payload = {
    firstName,
    lastName,
    currentPassword,
    newPassword,
    confirmPassword
  };

  try {
    const response = await fetch('UpdateAccount', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    });

    if (!response.ok) throw new Error('Network response was not ok');

    const result = await response.json();

    if (result.status === 'success') {
      Swal.fire({
        icon: 'success',
        title: 'Profile updated successfully',
        timer: 3000,
        showConfirmButton: false,
        timerProgressBar: true
      });
      // Clear password fields
      document.getElementById('currentPassword').value = '';
      document.getElementById('newPassword').value = '';
      document.getElementById('confirmPassword').value = '';
    } else {
      Swal.fire({
        icon: 'error',
        title: result.message || 'Update failed'
      });
    }
  } catch (error) {
    console.error('Error updating profile:', error);
    Swal.fire({
      icon: 'error',
      title: 'Error updating profile. Please try again later.'
    });
  }
}

function attachFormListener() {
  const form = document.querySelector('form');
  if (form) {
    form.addEventListener('submit', submitUpdateProfile);
  }
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
  loadUserProfile();
  attachFormListener();
});
