// employee.js

// Call function when the employee page is loaded
window.addEventListener('load', async () => {
    const userData = JSON.parse(sessionStorage.getItem('userData'));

    if (!userData || userData.role !== 'employee') {
        window.location.href = '404.html'; // Redirect if role is not 'employee'
        return;
    }

    console.log('Employee Data:', userData);

    try {
        const response = await fetch('http://localhost:8080/authentication/employee-page', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(userData),
        });

        if (response.ok) {
            const content = await response.json();
            document.getElementById('employee-content').innerHTML = `Welcome, ${content.employee_name}`;
        } else {
            console.log('Error Response:', response);
            window.location.href = '404.html';
            throw new Error('Employee page fetch failed');
        }
    } catch (error) {
        console.error('Error:', error);
        alert('An error occurred while processing your request.');
    }
});
