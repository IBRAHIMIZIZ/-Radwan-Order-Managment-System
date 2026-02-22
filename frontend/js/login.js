/**
 * Shows the relevant form (Market or Employee).
 */
function showForm(userType) {
    document.getElementById("Market-form").classList.add("hidden");
    document.getElementById("Employee-form").classList.add("hidden");
    document.getElementById("ForgotPassword-form").classList.add("hidden");

    if (userType === 'Market') {
        document.getElementById('Market-form').classList.remove('hidden');
    } else if (userType === 'Employee') {
        document.getElementById('Employee-form').classList.remove('hidden');
    }
}

/**
 * Shows forgot password form.
 */
function showForgotPassword() {
    document.getElementById('Employee-form').classList.add('hidden');
    document.getElementById('ForgotPassword-form').classList.remove('hidden');
}

/**
 * Goes back to employee login from forgot password.
 */
function goBack() {
    document.getElementById('ForgotPassword-form').classList.add('hidden');
    document.getElementById('Employee-form').classList.remove('hidden');
}

/**
 * Handles Market Login with event prevention.
 */
async function marketLogin(event) {
    event.preventDefault();
    const market_name = document.getElementById('market_name').value.trim();
    const password = document.getElementById('market_password').value.trim();

    try {
        const response = await fetch('http://localhost:8080/market/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ market_name, password }),
        });

        if (response.ok) {
            const data = await response.json();
            console.log("Market Login Successful:", data);

            sessionStorage.setItem('marketData', JSON.stringify(data));
            window.location.href = '../pages/market.html';
        } else if (response.status === 401) {
            alert('Unauthorized! Please check credentials.');
        } else {
            alert('Unexpected server error.');
        }
    } catch (error) {
        console.error('Market login error:', error);
        alert('An error occurred while connecting to server.');
    }
}

/**
 * Handles Employee Login event.
 */
async function employeeLogin(event) {
    event.preventDefault();
    const emailInput = document.getElementById('employee-email');
    const passwordInput = document.getElementById('employee-password');

    try {
        const response = await fetch('http://localhost:8080/employee/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                email: emailInput.value.trim(),
                password: passwordInput.value.trim(),
            }),
        });

        if (response.ok) {
            const data = await response.json();
            console.log('Employee Login Success:', data);

            sessionStorage.setItem('userData', JSON.stringify(data));
            if (data.role === 'employee') {
                window.location.href = '../pages/employeePage.html';
            } else if (data.role === 'admin') {
                window.location.href = '../pages/AdminDashboard.html';
            } else if (data.role === 'manager') {
                window.location.href = '../pages/manager.html';
            }
        } else if (response.status === 401) {
            alert('Unauthorized!');
        }
    } catch (error) {
        console.error('Error during employee login:', error);
        alert('An error occurred while connecting to server.');
    }
}

/**
 * Handles Password Reset.
 */
async function resetPassword(event) {
    event.preventDefault();

    const email = document.getElementById('forgot-email').value.trim();
    const birthday = document.getElementById('forgot-birthday').value;

    try {
        const response = await fetch('http://localhost:8080/employee/Forgot-Password', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ email, birthday }),
        });

        if (response.ok) {
            const data = await response.json();
            showPopup(data.email, data.newPassword);
            console.log('Reset response:', data);
        } else {
            alert('Password reset failed.');
        }
    } catch (error) {
        console.error('Error during forgot password:', error);
        alert('Server error. Please retry.');
    }
}

/**
 * Displays a popup/modal to show the new password and a button to copy it.
 * @param {string} email - User's email.
 * @param {string} password - Newly generated password.
 */
function showPopup(email, password) {
    document.getElementById('pop')
    // Create the modal overlay
    const modalOverlay = document.createElement('div');
    modalOverlay.style.position = 'fixed';
    modalOverlay.style.top = '0';
    modalOverlay.style.left = '0';
    modalOverlay.style.width = '100%';
    modalOverlay.style.height = '100%';
    modalOverlay.style.backgroundColor = 'rgba(0, 0, 0, 0.7)';
    modalOverlay.style.display = 'flex';
    modalOverlay.style.alignItems = 'center';
    modalOverlay.style.justifyContent = 'center';
    modalOverlay.style.zIndex = '1000';

    // Create the popup container
    const modalContent = document.createElement('div');
    modalContent.style.backgroundColor = '#fff';
    modalContent.style.padding = '20px';
    modalContent.style.borderRadius = '8px';
    modalContent.style.textAlign = 'center';
    modalContent.style.width = '400px';
    modalContent.style.boxShadow = '0 2px 10px rgba(0, 0, 0, 0.2)';

    // Add popup title
    const title = document.createElement('h3');
    title.innerText = 'Password Reset Successful';
    modalContent.appendChild(title);

    // Show email
    const emailText = document.createElement('p');
    emailText.innerText = `Email: ${email}`;
    modalContent.appendChild(emailText);

    // Show new password
    const passwordText = document.createElement('p');
    passwordText.innerText = `New Password: ${password}`;
    modalContent.appendChild(passwordText);

    // Add a Copy to Clipboard button
    const copyButton = document.createElement('button');
    copyButton.innerText = 'Copy Password';
    copyButton.style.marginTop = '10px';
    copyButton.style.padding = '10px 20px';
    copyButton.style.backgroundColor = '#007BFF';
    copyButton.style.color = '000000';
    copyButton.style.border = 'none';
    copyButton.style.borderRadius = '5px';
    copyButton.style.cursor = 'pointer';

    copyButton.addEventListener('click', () => {
        navigator.clipboard.writeText(password).then(() => {
            alert('Password copied to clipboard!');
        }).catch((error) => {
            console.error('Copy failed:', error);
            alert('Failed to copy password.');
        });
    });

    modalContent.appendChild(copyButton);

    // Add a close button
    const closeButton = document.createElement('button');
    closeButton.innerText = 'Close';
    closeButton.style.marginTop = '10px';
    closeButton.style.padding = '8px 15px';
    closeButton.style.backgroundColor = '#555';
    closeButton.style.color = '#fff';
    closeButton.style.border = 'none';
    closeButton.style.borderRadius = '5px';
    closeButton.style.cursor = 'pointer';

    closeButton.addEventListener('click', () => {
        modalOverlay.remove();
    });

    modalContent.appendChild(closeButton);

    // Add modal content to overlay
    modalOverlay.appendChild(modalContent);

    // Append to body
    document.body.appendChild(modalOverlay);

    // Close popup by clicking outside content
    modalOverlay.addEventListener('click', (e) => {
        if (e.target === modalOverlay) {
            modalOverlay.remove();
        }
    });
}
