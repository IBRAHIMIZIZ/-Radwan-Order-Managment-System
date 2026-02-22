window.addEventListener('load', async () => {
    const userData = JSON.parse(sessionStorage.getItem('userData'));

    if (!userData || userData.role !== 'manager') {
        window.location.href = '../pages/404.html'; // Redirect if role is not 'manager'
        return;
    }
    if (userData.pincode === 0) {
        sessionStorage.setItem('userData', JSON.stringify(userData)); // Correct serialization
        window.location.href = '../pages/manager-pin.html'; // Redirect to the page
    }

    console.log('Manager Data:', userData);

    try {
        const response = await fetch('http://localhost:8080/authentication/manager-page', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(userData),
        });

        if (response.status === 202) {
            // Redirect to manager PIN page if status code is 202
            window.location.href = '../pages/manager-pin.html';
        } else if (response.ok) {
            const content = await response.json();
            console.log('Manager page data:', content);

            // Update UI with manager details
            document.getElementById('name').innerText+=" "+ userData.employee_name;
            document.getElementById('email').innerText+=" "+ userData.email;
        } 
        else {
            console.error('Unexpected Response Status:', response.status);
            alert('Failed to load manager page. Please try again later.');
            window.location.href = '../pages/404.html';
        }
    } catch (error) {
        console.error('Error:', error);
        window.location.href = '../pages/404.html';
    }
});
