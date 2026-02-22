let employees = [] ;
function showCopyModal(email, password) {
    // Create the modal HTML
    const modal = document.createElement('div');
    modal.style.position = 'fixed';
    modal.style.top = '0';
    modal.style.left = '0';
    modal.style.width = '100%';
    modal.style.height = '100%';
    modal.style.backgroundColor = 'rgba(0, 0, 0, 0.5)';
    modal.style.display = 'flex';
    modal.style.alignItems = 'center';
    modal.style.justifyContent = 'center';
    modal.style.zIndex = '1000';

    // Create the modal content
    const modalContent = document.createElement('div');
    modalContent.style.backgroundColor = 'white';
    modalContent.style.padding = '20px';
    modalContent.style.borderRadius = '10px';
    modalContent.style.textAlign = 'center';
    modalContent.style.minWidth = '300px';

    const emailText = document.createElement('p');
    emailText.textContent = `Email: ${email}`;
    modalContent.appendChild(emailText);

    const passwordText = document.createElement('p');
    passwordText.textContent = `Password: ${password}`;
    modalContent.appendChild(passwordText);

    // Create the copy button
    const copyButton = document.createElement('button');
    copyButton.textContent = 'Copy Password';
    copyButton.style.marginTop = '10px';
    copyButton.style.padding = '10px';
    copyButton.style.backgroundColor = '#007BFF';
    copyButton.style.color = '#fff';
    copyButton.style.border = 'none';
    copyButton.style.borderRadius = '5px';
    copyButton.style.cursor = 'pointer';

    // Add the copy functionality
    copyButton.addEventListener('click', () => {
        // Copy the password to the clipboard
        navigator.clipboard.writeText(password).then(() => {
        }).catch((error) => {
            console.error('Error copying to clipboard:', error);
            alert('Failed to copy password.');
        });
    });

    modalContent.appendChild(copyButton);
    modal.appendChild(modalContent);

    // Add the modal to the body
    document.body.appendChild(modal);

    // Close the modal when clicked outside the modal content
    modal.addEventListener('click', (event) => {
        if (event.target === modal) {
            modal.remove();
        }
    });
}
document.getElementById('userForm').addEventListener('submit', async function(event) {
    event.preventDefault(); // Prevent form submission

    // Create the JSON data
    const formData = {
        employee_name: `${document.getElementById('first-name').value} ${document.getElementById('last-name').value}`,
        role: document.getElementById('role').value,
        birthday: document.getElementById('birthday').value,
        salary: parseFloat(document.getElementById('salary').value),
    };

    try {
        // Send data to the server
        const response = await fetch('http://localhost:8080/admin/save-user', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(formData),
        });

        const data = await response.json();

        if (response.ok) {
            showCopyModal(data.email,data.password)
        } else {
            alert('Error: ' + data.message); // Handle error response
        }
    } catch (error) {
        console.error('Error:', error);
        alert('An error occurred while processing your request.');
    }
});
async function getMarketsWithoutManager() {
    try {
        const response = await fetch('http://localhost:8080/market/market-without-manager', {
            method: 'GET',
        });
        
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        
        const managers = await response.json();
        console.log(managers);
        return managers;
    } catch (error) {
        console.error("Error fetching markets without manager:", error);
    }
}



